package com.hemovia.api.estoque.model.algorithm.structure;

public final class EmptyStackException extends RuntimeException {
    public EmptyStackException() { super("Não há operações para desfazer."); }
}
