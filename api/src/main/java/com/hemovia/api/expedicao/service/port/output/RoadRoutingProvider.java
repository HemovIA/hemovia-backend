package com.hemovia.api.expedicao.service.port.output;

import com.hemovia.api.expedicao.model.RoadSegment;
import com.hemovia.api.compartilhado.model.valueobject.GeoPoint;
import java.util.List;

public interface RoadRoutingProvider {
    RoadSegment route(GeoPoint from, GeoPoint to);

    // Retorna tempos direcionais em segundos. Um par desconectado recebe -1.
    default long[][] travelTimes(List<GeoPoint> points) {
        throw new UnsupportedOperationException("O provedor não oferece uma matriz viária.");
    }

    default RoadSegment route(List<GeoPoint> points) {
        if (points.size() == 2) {
            return route(points.getFirst(), points.getLast());
        }
        throw new UnsupportedOperationException("O provedor não oferece roteamento com várias paradas.");
    }
}
