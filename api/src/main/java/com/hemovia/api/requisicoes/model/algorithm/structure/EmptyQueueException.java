package com.hemovia.api.requisicoes.model.algorithm.structure;

public final class EmptyQueueException extends RuntimeException {
    public EmptyQueueException() { super("Não há requisições na fila."); }
}
