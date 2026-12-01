package com.hemovia.api.rede.dto.response;

import java.util.UUID;

public record BloodCenterResponse(UUID id, String name, String city, double latitude, double longitude) {
}
