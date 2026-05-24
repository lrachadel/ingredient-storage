package com.ingredientstorage.storageApi.dto;

import com.ingredientstorage.storageApi.enums.TipoIngrediente;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IngredienteRequest {

    @NotBlank(message = "Nome é obrigatório")
    private String nome;

    @NotNull(message = "Tipo é obrigatório")
    private TipoIngrediente tipo;

    @NotNull(message = "Quantidade é obrigatória")
    @Positive(message = "Quantidade deve ser positiva")
    private Double quantidade;

    @NotNull(message = "Compartimento é obrigatório")
    private Long compartimentoId;

    @NotBlank(message = "Responsável é obrigatório")
    private String responsavel;
}
