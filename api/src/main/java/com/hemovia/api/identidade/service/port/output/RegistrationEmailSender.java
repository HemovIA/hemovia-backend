package com.hemovia.api.identidade.service.port.output;

import com.hemovia.api.compartilhado.model.valueobject.Email;

public interface RegistrationEmailSender {
    void requireAvailable();

    void send(Email email, String token);
}
