package com.hemovia.api.expedicao.dto.response;

import com.hemovia.api.expedicao.dto.internal.TripPlan;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TripResponse(UUID id, UUID vehicleId, UUID driverId, Instant startedAt, Instant completedAt,
                           TripPlan plan, List<StopStatus> stopStatuses, String status,
                           String centerName, double centerLatitude, double centerLongitude) {
    public record StopStatus(int position, Instant deliveredAt) { }
}
