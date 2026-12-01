package com.hemovia.api.expedicao.service.usecase;

import com.hemovia.api.expedicao.dto.request.TripPlanRequest;
import com.hemovia.api.expedicao.dto.internal.TripPlan;
import com.hemovia.api.expedicao.dto.internal.TripPlan.Candidate;
import com.hemovia.api.expedicao.dto.internal.TripPlan.Conflict;
import com.hemovia.api.expedicao.dto.internal.TripPlan.Stop;
import com.hemovia.api.compartilhado.model.exception.InvalidDataException;
import com.hemovia.api.expedicao.model.exception.InvalidRouteException;
import com.hemovia.api.compartilhado.model.exception.ResourceNotFoundException;
import com.hemovia.api.compartilhado.model.valueobject.GeoPoint;
import com.hemovia.api.rede.repository.jpa.BloodCenterRepository;
import com.hemovia.api.expedicao.repository.jpa.VehicleRepository;
import com.hemovia.api.compartilhado.service.port.output.ClockProvider;
import com.hemovia.api.expedicao.service.port.output.RoadRoutingProvider;
import com.hemovia.api.expedicao.service.usecase.CalculateDeliveryRoute;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PreviewTrip {
    private final ListDispatchCandidates candidates;
    private final BloodCenterRepository centers;
    private final VehicleRepository vehicles;
    private final RoadRoutingProvider roads;
    private final ClockProvider clock;
    private final int maxStops;

    public PreviewTrip(ListDispatchCandidates candidates, BloodCenterRepository centers, VehicleRepository vehicles,
                       RoadRoutingProvider roads, ClockProvider clock,
                       @Value("${hemovia.routing.trip-max-stops:8}") int maxStops) {
        this.candidates = candidates;
        this.centers = centers;
        this.vehicles = vehicles;
        this.roads = roads;
        this.clock = clock;
        if (maxStops < 1 || maxStops > 9) {
            throw new IllegalArgumentException("O limite do roteiro deve estar entre 1 e 9 paradas.");
        }
        this.maxStops = maxStops;
    }

    @Transactional
    public TripPlan execute(TripPlanRequest input) {
        UUID centerId = candidates.centerId();
        if (Duration.between(clock.now(), input.departure()).abs().compareTo(Duration.ofDays(7)) > 0) {
            throw new InvalidDataException("Informe uma saída dentro dos próximos sete dias.");
        }
        var center = centers.findByIdAndDeletedAtIsNull(centerId)
                .orElseThrow(() -> new ResourceNotFoundException("Hemocentro", centerId));
        var origin = CalculateDeliveryRoute.location(center.getLatitude(), center.getLongitude(), "hemocentro " + center.getName());
        var vehicle = vehicles.findById(input.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Veículo", input.vehicleId()));
        candidates.validateDriver(input.driverId(), vehicle.getId());
        var cargo = candidates.selected(centerId, input.allocationIds()).stream()
                .map(ListDispatchCandidates::candidate).sorted(Comparator.comparing(Candidate::allocationId)).toList();
        if (cargo.stream().mapToInt(item -> item.bagIds().size()).sum() > vehicle.getCapacity()) {
            throw new InvalidDataException("A carga selecionada excede a capacidade do veículo.");
        }
        var grouped = cargo.stream().collect(Collectors.groupingBy(Candidate::hospitalId, TreeMap::new, Collectors.toList()));
        var stops = List.copyOf(grouped.values());
        if (stops.size() > maxStops) {
            throw new InvalidDataException("Selecione até " + maxStops + " hospitais por viagem.");
        }
        List<GeoPoint> points = new ArrayList<>();
        points.add(origin);
        stops.forEach(stop -> points.add(new GeoPoint(stop.getFirst().latitude(), stop.getFirst().longitude())));
        long[][] times = roads.travelTimes(points);
        long service = input.serviceMinutes() * 60L;
        var result = new StopSequenceOptimizer(stops, times, input.departure(), service, input.returnToCenter()).solve();
        if (result == null) {
            throw new InvalidRouteException("Não há caminho por rua que conecte todos os hospitais selecionados.");
        }
        List<GeoPoint> ordered = new ArrayList<>();
        ordered.add(origin);
        result.order().forEach(stop -> ordered.add(points.get(stop)));
        if (input.returnToCenter()) {
            ordered.add(origin);
        }
        var road = roads.route(ordered);
        long elapsed = 0;
        int from = 0;
        List<Stop> visits = new ArrayList<>();
        List<Conflict> conflicts = new ArrayList<>();
        for (int stop : result.order()) {
            elapsed += times[from][stop];
            var arrival = input.departure().plusSeconds(elapsed);
            elapsed += service;
            var delivery = input.departure().plusSeconds(elapsed);
            var items = stops.get(stop - 1);
            var first = items.getFirst();
            visits.add(new Stop(first.hospitalId(), first.hospitalName(), first.city(), first.deliveryAddress(),
                    first.latitude(), first.longitude(), arrival, delivery, items));
            items.stream().filter(item -> item.deadline() != null && delivery.isAfter(item.deadline()))
                    .map(item -> new Conflict(item.requestId(), item.deadline(), delivery)).forEach(conflicts::add);
            from = stop;
        }
        var jsonLine = new TripPlan.Geometry("LineString", road.geometry().stream()
                .map(point -> List.of(point.longitude(), point.latitude())).toList());
        var returnAt = input.returnToCenter() ? input.departure().plusSeconds(result.duration()) : null;
        String snapshot = centerId + "|" + input + "|" + visits + "|" + result.duration() + "|" + road.distanceKm() + "|" + jsonLine;
        String version = UUID.nameUUIDFromBytes(snapshot.getBytes(StandardCharsets.UTF_8)).toString();
        return new TripPlan(conflicts.isEmpty(), visits, conflicts, result.duration(),
                road.distanceKm(), jsonLine, returnAt, version);
    }
}
