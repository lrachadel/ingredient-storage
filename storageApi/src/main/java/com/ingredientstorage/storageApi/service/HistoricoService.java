package com.ingredientstorage.storageApi.service;

import com.ingredientstorage.storageApi.dto.HistoricoResponse;
import com.ingredientstorage.storageApi.repository.HistoricoMovimentacaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class HistoricoService {

    private static final Set<String> CAMPOS_PERMITIDOS = Set.of(
            "dataHora", "tipoOperacao", "tipoIngrediente", "quantidade", "responsavel"
    );

    private final HistoricoMovimentacaoRepository historicoMovimentacaoRepository;

    public List<HistoricoResponse> listar(String sortBy, String order) {
        if (!CAMPOS_PERMITIDOS.contains(sortBy)) {
            throw new IllegalArgumentException("Campo de ordenação inválido: " + sortBy);
        }
        Sort.Direction direction = order.equalsIgnoreCase("asc")
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
        if (!order.equalsIgnoreCase("asc") && !order.equalsIgnoreCase("desc")) {
            throw new IllegalArgumentException("Direção de ordenação inválida: " + order);
        }
        Sort sort = Sort.by(direction, sortBy);
        return historicoMovimentacaoRepository.findAll(sort).stream()
                .map(h -> new HistoricoResponse(
                        h.getId(),
                        h.getDataHora(),
                        h.getTipoOperacao(),
                        h.getQuantidade(),
                        h.getTipoIngrediente(),
                        h.getResponsavel(),
                        h.getIngrediente().getId(),
                        h.getIngrediente().getNome()
                ))
                .toList();
    }
}
