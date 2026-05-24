package com.ingredientstorage.storageApi.dto;

import com.ingredientstorage.storageApi.enums.TipoIngrediente;

public record CompartimentoDisponivelResponse(
        Long id,
        String nome,
        TipoIngrediente tipoAtual,
        Double quantidadeAtual,
        Double espacoLivre
) {
}
