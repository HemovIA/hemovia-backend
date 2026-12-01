package com.hemovia.api.expedicao.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record StartTripRequest(@NotNull @Valid TripPlanRequest plan, @NotNull UUID version) { }
