package com.hemovia.api.identidade.service.security;

import com.hemovia.api.identidade.service.port.output.SessionPolicy;
import com.hemovia.api.compartilhado.service.config.HemoviaProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

/*
Entrega à aplicação a duração do refresh token definida na configuração.
*/
@Component
public class ConfiguredSessionPolicy implements SessionPolicy {

    private final HemoviaProperties.Security security;

    public ConfiguredSessionPolicy(HemoviaProperties properties) {
        this.security = properties.security();
    }

    @Override
    public Duration refreshTokenTtl() {
        return Duration.ofDays(security.refreshTokenDays());
    }
}
