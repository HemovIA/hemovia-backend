package com.hemovia.api.expedicao.model.exception;




import com.hemovia.api.compartilhado.model.exception.DomainException;
public final class RoutingProviderUnavailableException extends DomainException {
    public RoutingProviderUnavailableException(String message) {
        super(message);
    }
    @Override public String code() {
        return "ROUTING_PROVIDER_UNAVAILABLE";
    }
}
