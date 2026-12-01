package com.hemovia.api.expedicao.dto.internal;
import com.hemovia.api.expedicao.model.enums.TransportStatus;
import java.util.UUID;
public record TransportQuery(UUID id, TransportStatus status, UUID requestId, UUID vehicleId) { }
