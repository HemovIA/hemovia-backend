package com.hemovia.api.estoque.model.domain;

// O hemocentro não tem bolsas elegíveis suficientes para a quantidade solicitada
public class EstoqueInsuficienteException extends RuntimeException {

    public EstoqueInsuficienteException(int elegiveis, int solicitadas) {
        super("Estoque insuficiente: " + elegiveis + " bolsas elegíveis para " + solicitadas + " solicitadas.");
    }
}
