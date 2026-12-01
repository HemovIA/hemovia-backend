package com.hemovia.api.doacao.model.exception;


import com.hemovia.api.compartilhado.model.exception.DomainException;
public class DonationChatUnavailableException extends DomainException {

    public DonationChatUnavailableException() {
        super("O assistente está temporariamente indisponível. Tente novamente mais tarde.");
    }

    @Override
    public String code() {
        return "DONATION_CHAT_UNAVAILABLE";
    }
}

