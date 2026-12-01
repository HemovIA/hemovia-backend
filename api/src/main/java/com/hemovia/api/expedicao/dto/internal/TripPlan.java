package com.hemovia.api.expedicao.dto.internal;

import com.hemovia.api.requisicoes.model.enums.RequestPriority;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TripPlan(boolean feasible, List<Stop> stops, List<Conflict> conflicts,
                       long durationSeconds, BigDecimal distanceKm, Geometry geometry,
                       Instant returnAt, String version) {
    public record Geometry(String type, List<List<Double>> coordinates) { }
    public record Candidate(UUID allocationId, UUID requestId, UUID hospitalId, String hospitalName,
                            String city, String deliveryAddress, double latitude, double longitude, RequestPriority priority,
                            Instant deadline, List<UUID> bagIds) { }
    public record Stop(UUID hospitalId, String hospitalName, String city, String deliveryAddress, double latitude, double longitude,
                       Instant arrival, Instant delivery, List<Candidate> cargo) { }
    public record Conflict(UUID requestId, Instant deadline, Instant estimatedDelivery) { }
    public record Driver(UUID id, String name) { }
}
