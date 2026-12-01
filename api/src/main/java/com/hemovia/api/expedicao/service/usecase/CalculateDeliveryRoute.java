package com.hemovia.api.expedicao.service.usecase;

import com.hemovia.api.expedicao.model.algorithm.graph.DeliveryWindow;
import com.hemovia.api.expedicao.model.algorithm.graph.Dijkstra;
import com.hemovia.api.expedicao.model.algorithm.graph.RoutingGraph;
import com.hemovia.api.compartilhado.model.enums.BloodComponent;
import com.hemovia.api.expedicao.model.exception.InvalidRouteException;
import com.hemovia.api.compartilhado.model.exception.ResourceNotFoundException;
import com.hemovia.api.compartilhado.model.valueobject.GeoPoint;
import com.hemovia.api.rede.repository.jpa.BloodCenterRepository;
import com.hemovia.api.rede.repository.jpa.HospitalRepository;
import com.hemovia.api.expedicao.repository.port.RouteGraphStore;
import com.hemovia.api.expedicao.service.config.RoutingProperties;
import com.hemovia.api.compartilhado.service.port.output.ClockProvider;
import com.hemovia.api.expedicao.service.port.output.RoadRoutingProvider;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class CalculateDeliveryRoute {
    private final RouteGraphStore graph;
    private final ClockProvider clock;
    private final RoutingProperties properties;
    private final BloodCenterRepository centers;
    private final HospitalRepository hospitals;
    private final RoadRoutingProvider roads;

    public CalculateDeliveryRoute(RouteGraphStore graph, ClockProvider clock, RoutingProperties properties,
                                  BloodCenterRepository centers, HospitalRepository hospitals, RoadRoutingProvider roads) {
        this.graph = graph;
        this.clock = clock;
        this.properties = properties;
        this.centers = centers;
        this.hospitals = hospitals;
        this.roads = roads;
    }

    public Dijkstra.Path execute(UUID centerId, UUID hospitalId, BloodComponent component, Instant deadline) {
        var center = centers.findActiveForUse(centerId)
                .orElseThrow(() -> new ResourceNotFoundException("Hemocentro", centerId));
        var hospital = hospitals.findById(hospitalId)
                .orElseThrow(() -> new ResourceNotFoundException("Hospital", hospitalId));
        var from = location(center.getLatitude(), center.getLongitude(), "hemocentro " + center.getName());
        var to = location(hospital.getLatitude(), hospital.getLongitude(), "hospital " + hospital.getName());
        DeliveryWindow.validate(component, deadline, clock.now(), 0, properties.getPlateletsMaxSeconds());
        var path = configuredPath(centerId, hospitalId);
        if (path == null) {
            var segment = roads.route(from, to);
            var edge = new RoutingGraph.Edge(centerId, centerId, hospitalId, segment.distanceKm(),
                    segment.durationSeconds(), segment.geometry());
            path = new Dijkstra.Path(List.of(), List.of(edge), segment.distanceKm(), segment.durationSeconds());
        }
        DeliveryWindow.validate(component, deadline, clock.now(), path.durationSeconds(), properties.getPlateletsMaxSeconds());
        return path;
    }

    private Dijkstra.Path configuredPath(UUID centerId, UUID hospitalId) {
        var from = graph.findNodeForBloodCenter(centerId);
        var to = graph.findNodeForHospital(hospitalId);
        if (from.isEmpty() || to.isEmpty()) {
            return null;
        }
        try {
            return Dijkstra.find(graph.loadGraph(), from.get().getId(), to.get().getId());
        } catch (InvalidRouteException unavailablePath) {
            return null;
        }
    }

    public static GeoPoint location(Double latitude, Double longitude, String establishment) {
        try {
            if (latitude != null && longitude != null) {
                return new GeoPoint(latitude, longitude);
            }
        } catch (InvalidRouteException invalidCoordinates) {
            // Report the establishment so dispatch can fix its registration.
        }
        throw new InvalidRouteException("Corrija as coordenadas no cadastro do " + establishment + ".");
    }
}
