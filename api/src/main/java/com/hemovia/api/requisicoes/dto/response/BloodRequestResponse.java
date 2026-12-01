package com.hemovia.api.requisicoes.dto.response;

import com.hemovia.api.requisicoes.model.enums.RequestStatus;
import java.util.UUID;

public record BloodRequestResponse(UUID id, RequestStatus status) { }
