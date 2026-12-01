package com.hemovia.api.estoque.model.exception;


import com.hemovia.api.compartilhado.model.exception.DomainException;
public final class InsufficientInventoryException extends DomainException {
    public InsufficientInventoryException() { super("Estoque compatível insuficiente para atender à requisição."); }
    @Override public String code() { return "INSUFFICIENT_INVENTORY"; }
}
