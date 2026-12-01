package com.hemovia.api.identidade.controller.security;

import com.hemovia.api.compartilhado.service.port.output.CurrentUserProvider;
import com.hemovia.api.identidade.model.exception.InvalidCredentialsException;
import com.hemovia.api.identidade.model.AuthenticatedUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/*
Lê o usuário autenticado do contexto do Spring Security, onde o filtro de cookie o colocou.
*/
@Component
public class SecurityContextCurrentUserProvider implements CurrentUserProvider {

    @Override
    public AuthenticatedUser current() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        // O principal só é do nosso tipo quando o filtro de cookie autenticou a requisição
        if (authentication != null && authentication.getPrincipal() instanceof AuthenticatedUser user) {
            return user;
        }
        throw new InvalidCredentialsException("Autenticação necessária.");
    }
}
