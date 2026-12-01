package com.hemovia.api.estoque.model.domain;

// Quantidade Solicitada: quantas bolsas a requisição pede, sempre um inteiro positivo
public record QuantidadeSolicitada(int valor) {

    public QuantidadeSolicitada {
        if (valor <= 0) {
            throw new IllegalArgumentException("A quantidade solicitada precisa ser maior que zero.");
        }
    }
}
