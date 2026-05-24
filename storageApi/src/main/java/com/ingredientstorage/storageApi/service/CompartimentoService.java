package com.ingredientstorage.storageApi.service;

import com.ingredientstorage.storageApi.dto.CompartimentoDisponivelResponse;
import com.ingredientstorage.storageApi.entity.Compartimento;
import com.ingredientstorage.storageApi.enums.TipoIngrediente;
import com.ingredientstorage.storageApi.repository.CompartimentoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CompartimentoService {

    private final CompartimentoRepository compartimentoRepository;

    public List<CompartimentoDisponivelResponse> listarDisponiveis(TipoIngrediente tipo, Double quantidade) {
        return compartimentoRepository.findAll().stream()
                .filter(c -> isCompartimentoDisponivel(c, tipo, quantidade))
                .map(c -> toResponse(c, tipo))
                .toList();
    }

    public List<CompartimentoDisponivelResponse> listarDisponiveisParaVenda(TipoIngrediente tipo) {
        return compartimentoRepository.findAll().stream()
                .filter(c -> c.getTipoAtual() == tipo && c.getQuantidadeAtual() > 0)
                .map(c -> toResponse(c, tipo))
                .toList();
    }

    private boolean isCompartimentoDisponivel(Compartimento c, TipoIngrediente tipo, Double quantidade) {
        if (c.getTipoAtual() != null && !c.getTipoAtual().equals(tipo)) {
            return false;
        }
        double espacoLivre = tipo.getCapacidadeMaxima() - c.getQuantidadeAtual();
        return espacoLivre >= quantidade;
    }

    private CompartimentoDisponivelResponse toResponse(Compartimento c, TipoIngrediente tipo) {
        double espacoLivre = tipo.getCapacidadeMaxima() - c.getQuantidadeAtual();
        return new CompartimentoDisponivelResponse(
                c.getId(),
                c.getNome(),
                c.getTipoAtual(),
                c.getQuantidadeAtual(),
                espacoLivre
        );
    }
}
