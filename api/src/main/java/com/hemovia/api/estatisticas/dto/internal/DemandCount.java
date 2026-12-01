package com.hemovia.api.estatisticas.dto.internal;

import java.util.UUID;

public record DemandCount(UUID hospitalId, String hospitalName, int quantity, long count) { }
