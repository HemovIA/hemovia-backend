package com.hemovia.api.requisicoes.repository.port;

import com.hemovia.api.estoque.model.entity.Allocation;
import com.hemovia.api.estoque.model.entity.AllocationItem;
import com.hemovia.api.estoque.model.entity.BloodBag;
import com.hemovia.api.requisicoes.model.entity.BloodRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RequestCancellationStore {
    Optional<BloodRequest> lockRequest(UUID requestId);
    List<Allocation> findAllocations(UUID requestId);
    List<AllocationItem> findItems(UUID requestId);
    List<BloodBag> lockBags(List<UUID> ids);
    boolean hasInTransitTransport(UUID requestId);
    boolean hasOtherActiveReservations(List<UUID> ids, UUID requestId);
}
