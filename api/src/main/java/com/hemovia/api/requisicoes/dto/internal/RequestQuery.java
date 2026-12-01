package com.hemovia.api.requisicoes.dto.internal;


import com.hemovia.api.compartilhado.model.enums.BloodComponent;
import com.hemovia.api.compartilhado.model.enums.BloodType;
import com.hemovia.api.compartilhado.model.enums.RhFactor;
import com.hemovia.api.requisicoes.model.enums.RequestPriority;
import com.hemovia.api.requisicoes.model.enums.RequestStatus;
import java.util.UUID;

public record RequestQuery(UUID id, RequestStatus status, UUID hospitalId, BloodType bloodType,
                           RhFactor rhFactor, BloodComponent component, RequestPriority priority) { }
