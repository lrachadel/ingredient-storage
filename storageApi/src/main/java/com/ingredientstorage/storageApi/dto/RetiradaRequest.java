package com.ingredientstorage.storageApi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RetiradaRequest(
        @NotNull(message = "Quantidade é obrigatória")
        @Positive(message = "Quantidade deve ser positiva")
        Double quantidade,

        @NotBlank(message = "Responsável é obrigatório")
        String responsavel
) {
}
