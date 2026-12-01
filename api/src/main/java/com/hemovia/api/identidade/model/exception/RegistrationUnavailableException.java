package com.hemovia.api.identidade.model.exception;


import com.hemovia.api.compartilhado.model.exception.DomainException;
public final class RegistrationUnavailableException extends DomainException {
    public RegistrationUnavailableException() {
        super("O envio da confirmação está indisponível. Tente novamente mais tarde.");
    }

    @Override
    public String code() {
        return "REGISTRATION_UNAVAILABLE";
    }
}
