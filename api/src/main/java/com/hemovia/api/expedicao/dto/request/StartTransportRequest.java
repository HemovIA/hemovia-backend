package com.hemovia.api.expedicao.dto.request;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record StartTransportRequest(@NotNull UUID allocationId, @NotNull UUID vehicleId) { }
