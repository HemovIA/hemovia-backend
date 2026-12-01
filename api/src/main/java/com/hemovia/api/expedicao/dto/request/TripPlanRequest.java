package com.hemovia.api.expedicao.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TripPlanRequest(
        @NotNull @Size(min = 1, max = 100) List<@NotNull UUID> allocationIds,
        @NotNull UUID vehicleId, @NotNull UUID driverId, @NotNull Instant departure,
        @NotNull @Min(1) @Max(120) Integer serviceMinutes, boolean returnToCenter) { }
