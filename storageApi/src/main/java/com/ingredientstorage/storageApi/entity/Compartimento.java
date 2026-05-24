package com.ingredientstorage.storageApi.entity;

import com.ingredientstorage.storageApi.enums.TipoIngrediente;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "compartimentos")
public class Compartimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Pattern(regexp = "^[Cc][1-5]$")
    @Column(unique = true, nullable = false)
    private String nome;

    @Enumerated(EnumType.STRING)
    private TipoIngrediente tipoAtual;

    @Column(nullable = false)
    private Double quantidadeAtual = 0.0;

    private LocalDateTime dataUltimaAtualizacao;

    @Version
    private Integer versao;
}
