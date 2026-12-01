package com.hemovia.api.expedicao.repository.jpa;

import com.hemovia.api.expedicao.model.entity.RouteEdge;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RouteEdgeRepository extends JpaRepository<RouteEdge, UUID> {
    boolean existsByFromNodeIdAndToNodeId(UUID from, UUID to);
}
