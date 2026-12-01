package com.hemovia.api.estoque.model.domain;

// Operação que quebraria uma invariante da Alocação
public class AlocacaoInvalidaException extends RuntimeException {

    public AlocacaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
