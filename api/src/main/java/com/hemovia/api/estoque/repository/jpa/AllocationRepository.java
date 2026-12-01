package com.hemovia.api.estoque.repository.jpa;

import com.hemovia.api.estoque.model.entity.Allocation;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AllocationRepository extends JpaRepository<Allocation, UUID> {
    Optional<Allocation> findById(@NotNull UUID id);
    List<Allocation> findByBloodCenter_IdAndStatus(UUID centerId, com.hemovia.api.estoque.model.enums.AllocationStatus status);
    boolean existsById(@NotNull UUID id);
    @Query("select a.request.id from Allocation a where a.id = :id")
    Optional<UUID> findRequestId(@Param("id") UUID id);
    @Query("select a from Allocation a where a.request.id = :requestId")
    List<Allocation> findByRequestId(@Param("requestId") UUID requestId);
}
