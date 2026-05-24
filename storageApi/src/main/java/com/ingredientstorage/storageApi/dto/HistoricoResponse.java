package com.ingredientstorage.storageApi.dto;

import com.ingredientstorage.storageApi.enums.TipoIngrediente;
import com.ingredientstorage.storageApi.enums.TipoOperacao;

import java.time.LocalDateTime;

public record HistoricoResponse(
        Long id,
        LocalDateTime dataHora,
        TipoOperacao tipoOperacao,
        Double quantidade,
        TipoIngrediente tipoIngrediente,
        String responsavel,
        Long ingredienteId,
        String ingredienteNome
) {
}
