package com.hemovia.api.requisicoes.dto.request;

import com.hemovia.api.requisicoes.model.enums.RequestPriority;
import com.hemovia.api.compartilhado.model.enums.BloodComponent;
import com.hemovia.api.compartilhado.model.enums.BloodType;
import com.hemovia.api.compartilhado.model.enums.RhFactor;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.Instant;

public record CreateBloodRequest(@NotNull BloodType bloodType, @NotNull RhFactor rhFactor,
        @NotNull BloodComponent component, @NotNull @Positive Integer quantity,
        @NotNull RequestPriority priority, @NotNull Instant deliveryDeadline) { }
