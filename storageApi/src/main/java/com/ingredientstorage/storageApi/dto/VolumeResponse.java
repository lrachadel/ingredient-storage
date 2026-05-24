package com.ingredientstorage.storageApi.dto;

import com.ingredientstorage.storageApi.enums.TipoIngrediente;

public record VolumeResponse(
        TipoIngrediente tipo,
        Double total
) {
}
