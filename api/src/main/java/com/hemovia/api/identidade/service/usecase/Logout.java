package com.hemovia.api.identidade.service.usecase;

import com.hemovia.api.compartilhado.service.port.output.ClockProvider;
import com.hemovia.api.identidade.repository.port.RefreshTokenRepository;
import com.hemovia.api.identidade.service.port.output.TokenHasher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/*
Encerra a sessão revogando o refresh token. É idempotente: sair duas vezes, ou com um token que não existe, não dá erro.
*/
@Service
@Transactional
public class Logout {

    private final RefreshTokenRepository refreshTokens;
    private final TokenHasher tokenHasher;
    private final ClockProvider clock;

    public Logout(RefreshTokenRepository refreshTokens, TokenHasher tokenHasher, ClockProvider clock) {
        this.refreshTokens = refreshTokens;
        this.tokenHasher = tokenHasher;
        this.clock = clock;
    }

    public void execute(String rawRefreshToken) {
        // Sem token não há o que revogar
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }
        // Se o token existe, é revogado; se não existe, não há nada a fazer
        refreshTokens.findByTokenHash(tokenHasher.sha256(rawRefreshToken)).ifPresent(token -> {
            token.revoke(clock.now(), null);
            refreshTokens.save(token);
        });
    }
}
