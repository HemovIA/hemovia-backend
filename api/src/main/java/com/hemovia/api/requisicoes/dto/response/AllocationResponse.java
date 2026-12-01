package com.hemovia.api.requisicoes.dto.response;


import com.hemovia.api.expedicao.dto.response.RouteResponse;
import com.hemovia.api.requisicoes.model.enums.RequestStatus;
import java.util.List;
import java.util.UUID;

public record AllocationResponse(UUID id, UUID requestId, RequestStatus status, List<UUID> bloodBagIds,
                                 RouteResponse route) {
    public AllocationResponse { bloodBagIds = List.copyOf(bloodBagIds); }
}
