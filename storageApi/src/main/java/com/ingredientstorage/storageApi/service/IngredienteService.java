package com.ingredientstorage.storageApi.service;

import com.ingredientstorage.storageApi.dto.IngredienteRequest;
import com.ingredientstorage.storageApi.dto.IngredienteResponse;
import com.ingredientstorage.storageApi.dto.RetiradaRequest;
import com.ingredientstorage.storageApi.dto.VolumeResponse;
import com.ingredientstorage.storageApi.enums.TipoIngrediente;
import com.ingredientstorage.storageApi.entity.Compartimento;
import com.ingredientstorage.storageApi.entity.HistoricoMovimentacao;
import com.ingredientstorage.storageApi.entity.Ingrediente;
import com.ingredientstorage.storageApi.enums.TipoOperacao;
import com.ingredientstorage.storageApi.exception.ConflictException;
import com.ingredientstorage.storageApi.exception.RecursoNaoEncontradoException;
import com.ingredientstorage.storageApi.exception.RegraDeNegocioException;
import com.ingredientstorage.storageApi.repository.CompartimentoRepository;
import com.ingredientstorage.storageApi.repository.HistoricoMovimentacaoRepository;
import com.ingredientstorage.storageApi.repository.IngredienteRepository;
import com.ingredientstorage.storageApi.validation.CompartimentoValidator;
import jakarta.persistence.OptimisticLockException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
public class IngredienteService {

    private final IngredienteRepository ingredienteRepository;
    private final CompartimentoRepository compartimentoRepository;
    private final HistoricoMovimentacaoRepository historicoMovimentacaoRepository;
    private final CompartimentoValidator compartimentoValidator;
    private final TransactionTemplate transactionTemplate;

    private static final int MAX_RETRIES = 3;
    private static final long RETRY_DELAY_MS = 100L;

    public IngredienteResponse cadastrar(IngredienteRequest request) {
        return retry(() -> cadastrarEmTransacao(request));
    }

    public List<IngredienteResponse> listarTodos() {
        return ingredienteRepository.findAll().stream()
                .map(i -> toResponse(i, i.getCompartimento()))
                .toList();
    }

    public IngredienteResponse buscarPorId(Long id) {
        Ingrediente ingrediente = ingredienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ingrediente não encontrado"));
        return toResponse(ingrediente, ingrediente.getCompartimento());
    }

    public IngredienteResponse retirar(Long id, RetiradaRequest request) {
        return retry(() -> retirarEmTransacao(id, request));
    }

    public List<VolumeResponse> calcularVolumePorTipo() {
        return ingredienteRepository.calcularVolumePorTipo().stream()
                .map(result -> new VolumeResponse(
                        (TipoIngrediente) result[0],
                        (Double) result[1]
                ))
                .toList();
    }

    private IngredienteResponse cadastrarEmTransacao(IngredienteRequest request) {
        Compartimento compartimento = compartimentoRepository
                .findById(request.getCompartimentoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Compartimento não encontrado: " + request.getCompartimentoId()));

        compartimentoValidator.validarTipoUnico(compartimento, request.getTipo());
        compartimentoValidator.validarCapacidade(compartimento, request.getTipo(), request.getQuantidade());
        compartimentoValidator.validarTrocaTipoPorData(compartimento, request.getTipo());

        Ingrediente ingrediente = new Ingrediente();
        ingrediente.setNome(request.getNome());
        ingrediente.setTipo(request.getTipo());
        ingrediente.setQuantidade(request.getQuantidade());
        ingrediente.setResponsavel(request.getResponsavel());
        ingrediente.setDataCadastro(LocalDateTime.now());
        ingrediente.setCompartimento(compartimento);
        ingrediente = ingredienteRepository.save(ingrediente);

        atualizarCompartimento(compartimento, request);
        registrarHistorico(ingrediente, request.getQuantidade(), request.getTipo(), request.getResponsavel(), TipoOperacao.ENTRADA);

        return toResponse(ingrediente, compartimento);
    }

    private IngredienteResponse retirarEmTransacao(Long id, RetiradaRequest request) {
        Ingrediente ingrediente = ingredienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ingrediente não encontrado"));

        if (request.quantidade() > ingrediente.getQuantidade()) {
            throw new RegraDeNegocioException(
                    "Saldo insuficiente. Disponível: " + ingrediente.getQuantidade() +
                    ", solicitado: " + request.quantidade());
        }

        ingrediente.setQuantidade(ingrediente.getQuantidade() - request.quantidade());
        ingredienteRepository.save(ingrediente);

        Compartimento compartimento = ingrediente.getCompartimento();
        compartimento.setQuantidadeAtual(compartimento.getQuantidadeAtual() - request.quantidade());
        compartimento.setDataUltimaAtualizacao(LocalDateTime.now());
        compartimentoRepository.save(compartimento);

        registrarHistorico(ingrediente, request.quantidade(), ingrediente.getTipo(),
                request.responsavel(), TipoOperacao.SAIDA);

        return toResponse(ingrediente, compartimento);
    }

    private <T> T retry(Supplier<T> operation) {
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                return transactionTemplate.execute(status -> operation.get());
            } catch (OptimisticLockException e) {
                if (attempt == MAX_RETRIES) {
                    throw new ConflictException("O recurso foi modificado por outra requisição. Tente novamente.");
                }
                try {
                    Thread.sleep(RETRY_DELAY_MS);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new ConflictException("Operação interrompida durante retry.");
                }
            }
        }
        throw new ConflictException("O recurso foi modificado por outra requisição. Tente novamente.");
    }

    private void atualizarCompartimento(Compartimento compartimento, IngredienteRequest request) {
        compartimento.setTipoAtual(request.getTipo());
        compartimento.setQuantidadeAtual(compartimento.getQuantidadeAtual() + request.getQuantidade());
        compartimento.setDataUltimaAtualizacao(LocalDateTime.now());
        compartimentoRepository.save(compartimento);
    }

    private void registrarHistorico(Ingrediente ingrediente, Double quantidade, TipoIngrediente tipoIngrediente, String responsavel, TipoOperacao tipoOperacao) {
        HistoricoMovimentacao historico = new HistoricoMovimentacao();
        historico.setDataHora(LocalDateTime.now());
        historico.setTipoOperacao(tipoOperacao);
        historico.setQuantidade(quantidade);
        historico.setTipoIngrediente(tipoIngrediente);
        historico.setResponsavel(responsavel);
        historico.setIngrediente(ingrediente);
        historicoMovimentacaoRepository.save(historico);
    }

    private IngredienteResponse toResponse(Ingrediente ingrediente, Compartimento compartimento) {
        return new IngredienteResponse(
                ingrediente.getId(),
                ingrediente.getNome(),
                ingrediente.getTipo(),
                ingrediente.getQuantidade(),
                ingrediente.getResponsavel(),
                ingrediente.getDataCadastro(),
                compartimento.getId(),
                compartimento.getNome()
        );
    }

    private String unidadeMedida(String tipo) {
        return switch (tipo) {
            case "LIQUIDOS" -> "L";
            default -> "kg";
        };
    }
}
