package com.hemovia.api.service.usecase.transport;

import com.hemovia.api.dto.request.StartTripRequest;
import com.hemovia.api.dto.internal.TripPlan;
import com.hemovia.api.dto.response.TripResponse;
import com.hemovia.api.model.enums.AllocationStatus;
import com.hemovia.api.model.enums.BloodBagStatus;
import com.hemovia.api.model.enums.RequestStatus;
import com.hemovia.api.model.enums.ReservationStatus;
import com.hemovia.api.model.exception.InvalidStateTransitionException;
import com.hemovia.api.model.exception.ResourceNotFoundException;
import com.hemovia.api.model.exception.VehicleUnavailableException;
import com.hemovia.api.repository.adapter.TripStore;
import com.hemovia.api.repository.port.TransportLifecycleStore;
import com.hemovia.api.service.port.output.ClockProvider;
import java.time.Duration;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StartTrip {
    private final PreviewTrip preview;
    private final ListDispatchCandidates candidates;
    private final TransportLifecycleStore lifecycle;
    private final TripStore trips;
    private final ClockProvider clock;

    public StartTrip(PreviewTrip preview, ListDispatchCandidates candidates, TransportLifecycleStore lifecycle,
                     TripStore trips, ClockProvider clock) {
        this.preview = preview;
        this.candidates = candidates;
        this.lifecycle = lifecycle;
        this.trips = trips;
        this.clock = clock;
    }

    @Transactional
    public TripResponse execute(StartTripRequest input) {
        var planInput = input.plan();
        UUID centerId = candidates.centerId();
        var requestIds = planInput.allocationIds().stream().map(id -> lifecycle.allocationRequestId(id)
                .orElseThrow(() -> new InvalidStateTransitionException("A alocação " + id + " ficou indisponível.")))
                .distinct().sorted().toList();
        for (UUID requestId : requestIds) {
            lifecycle.lockRequest(requestId).orElseThrow(TransportLifecycle::invalidState);
        }
        if (!lifecycle.lockActiveCenter(centerId)) {
            throw new ResourceNotFoundException("Hemocentro", centerId);
        }
        var vehicle = lifecycle.lockVehicle(planInput.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Veículo", planInput.vehicleId()));
        if (lifecycle.vehicleInTransit(vehicle.getId())) {
            throw new VehicleUnavailableException();
        }

        var calculated = preview.execute(planInput);
        if (!calculated.feasible() || !input.version().toString().equals(calculated.version())) {
            throw new InvalidStateTransitionException("O plano mudou ou está inviável. Calcule o roteiro novamente.");
        }
        var now = clock.now();
        if (now.isBefore(planInput.departure())) {
            throw new InvalidStateTransitionException("O horário planejado de saída ainda não chegou. Ajuste o horário para sair agora.");
        }
        Duration delay = Duration.between(planInput.departure(), now);
        var shifted = calculated.stops().stream().map(stop -> new TripPlan.Stop(
                stop.hospitalId(), stop.hospitalName(), stop.city(), stop.deliveryAddress(), stop.latitude(), stop.longitude(),
                stop.arrival().plus(delay), stop.delivery().plus(delay), stop.cargo())).toList();
        for (var stop : shifted) {
            for (var item : stop.cargo()) {
                if (item.deadline() != null && stop.delivery().isAfter(item.deadline())) {
                    throw new InvalidStateTransitionException("A requisição " + item.requestId()
                            + " ultrapassa o prazo com o horário atual. Calcule o roteiro novamente.");
                }
                var allocation = lifecycle.allocation(item.allocationId()).orElseThrow(TransportLifecycle::invalidState);
                var request = allocation.getRequest();
                var bags = TransportLifecycle.validateBatch(lifecycle, request, allocation,
                        ReservationStatus.RESERVED, BloodBagStatus.RESERVED);
                TransportLifecycle.validateDeparture(bags, request, stop.delivery());
                request.setStatus(RequestStatus.IN_TRANSIT);
                allocation.setStatus(AllocationStatus.IN_TRANSIT);
                TransportLifecycle.activeItems(lifecycle, request.getId()).forEach(i -> i.setStatus(ReservationStatus.IN_TRANSIT));
                bags.forEach(bag -> bag.setStatus(BloodBagStatus.IN_TRANSIT));
            }
        }
        var snapshot = new TripPlan(true, shifted, calculated.conflicts(), calculated.durationSeconds(),
                calculated.distanceKm(), calculated.geometry(),
                calculated.returnAt() == null ? null : calculated.returnAt().plus(delay), calculated.version());
        UUID id = trips.create(centerId, vehicle.getId(), planInput.driverId(), now, snapshot);
        return QueryTrips.response(trips, trips.find(id, false).orElseThrow());
    }
}
