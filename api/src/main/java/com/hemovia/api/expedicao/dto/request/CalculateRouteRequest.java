package com.hemovia.api.expedicao.dto.request;

import com.hemovia.api.compartilhado.model.enums.BloodComponent;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

public record CalculateRouteRequest(@NotNull UUID hospitalId, @NotNull BloodComponent component,
                                    @NotNull Instant deliveryDeadline) { }
