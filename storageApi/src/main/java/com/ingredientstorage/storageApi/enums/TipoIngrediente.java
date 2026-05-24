package com.ingredientstorage.storageApi.enums;

public enum TipoIngrediente {
    SECOS(600),
    LIQUIDOS(500),
    REFRIGERADOS(400);

    private final double capacidadeMaxima;

    TipoIngrediente(double capacidadeMaxima) {
        this.capacidadeMaxima = capacidadeMaxima;
    }

    public double getCapacidadeMaxima() {
        return capacidadeMaxima;
    }
}
