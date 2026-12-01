package com.hemovia.api.expedicao.model.exception;


import com.hemovia.api.compartilhado.model.exception.DomainException;
public final class InvalidRouteException extends DomainException {
    public InvalidRouteException(String message) { super(message); }
    @Override public String code() { return "INVALID_ROUTE"; }
}
