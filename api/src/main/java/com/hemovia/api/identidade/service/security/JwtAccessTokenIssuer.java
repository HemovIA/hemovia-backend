package com.hemovia.api.identidade.service.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.hemovia.api.identidade.service.port.output.AccessTokenIssuer;
import com.hemovia.api.identidade.dto.internal.IssuedToken;
import com.hemovia.api.identidade.model.enums.Role;
import com.hemovia.api.identidade.model.exception.InvalidCredentialsException;
import com.hemovia.api.identidade.model.AuthenticatedUser;
import com.hemovia.api.identidade.model.User;
import com.hemovia.api.compartilhado.service.config.HemoviaProperties;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/*
Emite e confere o access token: JWT assinado com HMAC-256, curto (15 minutos por padrão).
O token leva o id (sub), o papel e o vínculo, para as rotas decidirem sem ir ao banco a cada requisição.
*/
@Component
public class JwtAccessTokenIssuer implements AccessTokenIssuer {

    // Nomes das claims próprias do sistema
    private static final String ROLE = "role";
    private static final String HOSPITAL = "hospitalId";
    private static final String BLOOD_CENTER = "bloodCenterId";
    private static final String VEHICLE = "vehicleId";

    // Dez anos em segundos: desliga, dentro da biblioteca, as conferências de data feitas com o relógio do sistema
    private static final long LEEWAY_SECONDS = 315_360_000L;

    private final Algorithm algorithm;
    private final Duration ttl;
    private final Clock clock;

    public JwtAccessTokenIssuer(HemoviaProperties properties, Clock clock) {
        this.algorithm = Algorithm.HMAC256(properties.security().jwtSecret());
        this.ttl = Duration.ofMinutes(properties.security().accessTokenMinutes());
        this.clock = clock;
    }

    @Override
    public IssuedToken issue(User user) {
        Instant now = clock.instant();
        Instant expiresAt = now.plus(ttl);
        JWTCreator.Builder token = JWT.create()
                .withSubject(user.id().toString())
                .withIssuedAt(now)
                .withExpiresAt(expiresAt);
        // Usuário antigo sem papel gera token sem a claim de papel; o acesso é negado mais adiante
        if (user.role() != null) {
            token.withClaim(ROLE, user.role().name());
        }
        withLink(token, HOSPITAL, user.hospitalId());
        withLink(token, BLOOD_CENTER, user.bloodCenterId());
        withLink(token, VEHICLE, user.vehicleId());
        return new IssuedToken(token.sign(algorithm), expiresAt);
    }

    @Override
    public AuthenticatedUser verify(String token) {
        try {
            // A biblioteca confere a assinatura com o relógio do sistema; por isso a tolerância de datas é enorme,
            // e a validade é conferida logo abaixo com o NOSSO relógio, o que deixa os testes "viajarem no tempo"
            DecodedJWT jwt = JWT.require(algorithm).acceptExpiresAt(LEEWAY_SECONDS).acceptIssuedAt(LEEWAY_SECONDS)
                    .build().verify(token);
            Instant expiresAt = jwt.getExpiresAtAsInstant();
            if (expiresAt == null || !clock.instant().isBefore(expiresAt)) {
                throw new InvalidCredentialsException("Sessão inválida ou expirada.");
            }
            String role = jwt.getClaim(ROLE).asString();
            return new AuthenticatedUser(UUID.fromString(jwt.getSubject()), role == null ? null : Role.valueOf(role),
                    link(jwt, HOSPITAL), link(jwt, BLOOD_CENTER), link(jwt, VEHICLE));
        } catch (JWTVerificationException | IllegalArgumentException invalid) {
            // Assinatura errada, token vencido, lixo ou claim estranha: tudo vira a mesma falha de sessão
            throw new InvalidCredentialsException("Sessão inválida ou expirada.");
        }
    }

    // Só grava a claim do vínculo quando ele existe
    private static void withLink(JWTCreator.Builder token, String name, UUID id) {
        if (id != null) {
            token.withClaim(name, id.toString());
        }
    }

    // Lê a claim do vínculo; ausente vira nulo
    private static UUID link(DecodedJWT jwt, String name) {
        String id = jwt.getClaim(name).asString();
        return id == null ? null : UUID.fromString(id);
    }
}
