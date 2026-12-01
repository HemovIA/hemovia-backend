package com.hemovia.api.requisicoes.model.exception;


import com.hemovia.api.compartilhado.model.exception.DomainException;
public final class RequestAlreadyProcessedException extends DomainException {
    public RequestAlreadyProcessedException() { super("A requisição já foi processada."); }
    @Override public String code() { return "REQUEST_ALREADY_PROCESSED"; }
}
