package com.ingredientstorage.storageApi.validation;

import com.ingredientstorage.storageApi.entity.Compartimento;
import com.ingredientstorage.storageApi.enums.TipoIngrediente;
import com.ingredientstorage.storageApi.exception.RegraDeNegocioException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class CompartimentoValidator {

    public void validarTipoUnico(Compartimento compartimento, TipoIngrediente tipo) {
        if (compartimento.getTipoAtual() != null
                && !compartimento.getTipoAtual().equals(tipo)) {
            throw new RegraDeNegocioException(
                    "Compartimento já armazena outro tipo de ingrediente");
        }
    }

    public void validarCapacidade(Compartimento compartimento, TipoIngrediente tipo, Double quantidade) {
        double capacidadeMaxima = tipo.getCapacidadeMaxima();
        double novaQuantidade = compartimento.getQuantidadeAtual() + quantidade;
        if (novaQuantidade > capacidadeMaxima) {
            throw new RegraDeNegocioException(
                    "Capacidade insuficiente no compartimento. Máximo permitido: "
                            + capacidadeMaxima + " " + unidadeMedida(tipo.name()));
        }
    }

    public void validarTrocaTipoPorData(Compartimento compartimento, TipoIngrediente tipo) {
        if (compartimento.getTipoAtual() != null
                && !compartimento.getTipoAtual().equals(tipo)
                && compartimento.getDataUltimaAtualizacao() != null) {
            LocalDate hoje = LocalDate.now();
            LocalDate dataUltima = compartimento.getDataUltimaAtualizacao().toLocalDate();
            if (dataUltima.equals(hoje)) {
                throw new RegraDeNegocioException(
                        "Compartimento só pode mudar de tipo no dia seguinte");
            }
        }
    }

    private String unidadeMedida(String tipo) {
        return switch (tipo) {
            case "LIQUIDOS" -> "L";
            default -> "kg";
        };
    }
}
