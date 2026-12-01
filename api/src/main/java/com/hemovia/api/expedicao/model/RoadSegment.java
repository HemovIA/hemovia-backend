package com.hemovia.api.expedicao.model;

import com.hemovia.api.compartilhado.model.valueobject.GeoPoint;
import java.math.BigDecimal;
import java.util.List;

public record RoadSegment(BigDecimal distanceKm, long durationSeconds, List<GeoPoint> geometry) {
    public RoadSegment {
        geometry = List.copyOf(geometry);
    }
}
