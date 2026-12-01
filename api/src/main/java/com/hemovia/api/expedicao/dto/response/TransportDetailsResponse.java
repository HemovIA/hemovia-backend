package com.hemovia.api.expedicao.dto.response;

import com.hemovia.api.requisicoes.dto.response.BloodRequestDetailsResponse;
import java.util.List;
import java.util.UUID;
public record TransportDetailsResponse(TransportSummaryResponse transport, BloodRequestDetailsResponse.StoredRoute route, List<UUID> bloodBagIds) { }
