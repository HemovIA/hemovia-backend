package com.hemovia.api.compartilhado.service.port.output;

import com.hemovia.api.identidade.model.AuthenticatedUser;

/*
Porta de saída: quem é o usuário autenticado na requisição atual.
*/
public interface CurrentUserProvider {

    // Lança InvalidCredentialsException se não houver ninguém autenticado
    AuthenticatedUser current();
}
