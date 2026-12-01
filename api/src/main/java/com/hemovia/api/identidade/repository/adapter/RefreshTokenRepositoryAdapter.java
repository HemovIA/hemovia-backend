package com.hemovia.api.identidade.repository.adapter;

import com.hemovia.api.identidade.repository.port.RefreshTokenRepository;
import com.hemovia.api.identidade.model.RefreshToken;
import com.hemovia.api.identidade.repository.mapper.RefreshTokenPersistenceMapper;
import com.hemovia.api.identidade.repository.jpa.SpringDataRefreshTokenRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/*
Liga a porta de refresh tokens da aplicação ao Spring Data JPA.
*/
@Component
public class RefreshTokenRepositoryAdapter implements RefreshTokenRepository {

    private final SpringDataRefreshTokenRepository jpa;

    public RefreshTokenRepositoryAdapter(SpringDataRefreshTokenRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public RefreshToken save(RefreshToken token) {
        return RefreshTokenPersistenceMapper.toDomain(jpa.save(RefreshTokenPersistenceMapper.toEntity(token)));
    }

    @Override
    public Optional<RefreshToken> findByTokenHash(String tokenHash) {
        return jpa.findByTokenHash(tokenHash).map(RefreshTokenPersistenceMapper::toDomain);
    }

    @Override
    public void revokeFamily(UUID familyId, Instant now) {
        jpa.revokeFamily(familyId, now);
    }

    @Override
    public void revokeAllOfUser(UUID userId, Instant now) {
        jpa.revokeAllOfUser(userId, now);
    }
}
