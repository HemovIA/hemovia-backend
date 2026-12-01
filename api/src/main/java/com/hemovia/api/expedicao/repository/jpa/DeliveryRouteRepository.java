package com.hemovia.api.expedicao.repository.jpa;

import com.hemovia.api.expedicao.model.entity.DeliveryRoute;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DeliveryRouteRepository extends JpaRepository<DeliveryRoute, UUID> {
    Optional<DeliveryRoute> findById(@NotNull UUID id);
    boolean existsById(@NotNull UUID id);
}
