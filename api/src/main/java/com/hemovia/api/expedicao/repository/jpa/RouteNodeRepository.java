package com.hemovia.api.expedicao.repository.jpa;

import com.hemovia.api.expedicao.model.entity.RouteNode;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RouteNodeRepository extends JpaRepository<RouteNode, UUID> {
    Optional<RouteNode> findByBloodCenterId(UUID id);
    Optional<RouteNode> findByHospitalId(UUID id);
}
