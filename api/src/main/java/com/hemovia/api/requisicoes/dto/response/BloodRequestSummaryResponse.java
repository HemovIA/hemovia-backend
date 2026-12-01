package com.hemovia.api.requisicoes.dto.response;


import com.hemovia.api.compartilhado.model.enums.BloodComponent;
import com.hemovia.api.compartilhado.model.enums.BloodType;
import com.hemovia.api.compartilhado.model.enums.RhFactor;
import com.hemovia.api.requisicoes.model.enums.RequestPriority;
import com.hemovia.api.requisicoes.model.enums.RequestStatus;
import java.time.Instant;
import java.util.UUID;

public record BloodRequestSummaryResponse(UUID id, UUID hospitalId, String hospitalName, BloodType bloodType,
        RhFactor rhFactor, BloodComponent component, int quantity, RequestPriority priority,
        Instant deliveryDeadline, RequestStatus status, Instant createdAt, Instant updatedAt) { }
