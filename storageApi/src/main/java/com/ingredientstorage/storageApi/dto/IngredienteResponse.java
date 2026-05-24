package com.ingredientstorage.storageApi.dto;

import com.ingredientstorage.storageApi.enums.TipoIngrediente;

import java.time.LocalDateTime;

public record IngredienteResponse(
        Long id,
        String nome,
        TipoIngrediente tipo,
        Double quantidade,
        String responsavel,
        LocalDateTime dataCadastro,
        Long compartimentoId,
        String compartimentoNome
) {
}
