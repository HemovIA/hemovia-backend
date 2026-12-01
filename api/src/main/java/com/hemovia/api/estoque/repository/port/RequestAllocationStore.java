package com.hemovia.api.estoque.repository.port;

import com.hemovia.api.expedicao.model.algorithm.graph.Dijkstra;
import com.hemovia.api.expedicao.model.entity.DeliveryRoute;
import com.hemovia.api.estoque.model.entity.Allocation;
import com.hemovia.api.estoque.model.entity.BloodBag;
import com.hemovia.api.requisicoes.model.entity.BloodRequest;
import com.hemovia.api.compartilhado.model.enums.BloodComponent;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RequestAllocationStore {
    Optional<BloodRequest> lockRequest(UUID requestId);
    List<BloodBag> lockEligibleBags(UUID centerId, BloodComponent component, LocalDate today);
    Allocation reserve(BloodRequest request, UUID centerId, List<BloodBag> bags);
    DeliveryRoute saveRoute(Allocation allocation, Dijkstra.Path path);
}
