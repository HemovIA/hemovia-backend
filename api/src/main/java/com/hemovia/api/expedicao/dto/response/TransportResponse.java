package com.hemovia.api.expedicao.dto.response;

import com.hemovia.api.expedicao.model.enums.TransportStatus;
import java.time.Instant;
import java.util.UUID;

public record TransportResponse(UUID id, UUID allocationId, UUID requestId, UUID routeId, UUID vehicleId,
                                TransportStatus status, Instant startedAt, Instant completedAt) { }
