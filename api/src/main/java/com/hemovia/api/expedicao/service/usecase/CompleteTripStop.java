package com.hemovia.api.expedicao.service.usecase;

import com.hemovia.api.expedicao.dto.response.TripResponse;
import com.hemovia.api.estoque.model.enums.AllocationStatus;
import com.hemovia.api.estoque.model.enums.BloodBagStatus;
import com.hemovia.api.requisicoes.model.enums.RequestStatus;
import com.hemovia.api.estoque.model.enums.ReservationStatus;
import com.hemovia.api.compartilhado.model.exception.InvalidStateTransitionException;
import com.hemovia.api.compartilhado.model.exception.ResourceNotFoundException;
import com.hemovia.api.expedicao.repository.adapter.TripStore;
import com.hemovia.api.expedicao.repository.adapter.TripStore.Trip;
import com.hemovia.api.expedicao.repository.port.TransportLifecycleStore;
import com.hemovia.api.compartilhado.service.port.output.ClockProvider;
import com.hemovia.api.compartilhado.service.port.output.CurrentUserProvider;
import java.util.Comparator;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompleteTripStop {
    private final TripStore trips;
    private final TransportLifecycleStore lifecycle;
    private final CurrentUserProvider users;
    private final ClockProvider clock;

    public CompleteTripStop(TripStore trips, TransportLifecycleStore lifecycle, CurrentUserProvider users,
                            ClockProvider clock) {
        this.trips = trips;
        this.lifecycle = lifecycle;
        this.users = users;
        this.clock = clock;
    }

    @Transactional
    public TripResponse execute(UUID id, int position) {
        var trip = assigned(id);
        var statuses = trips.statuses(id);
        if (position < 1 || position > statuses.size()) {
            throw new ResourceNotFoundException("Parada", id);
        }
        if (statuses.get(position - 1).deliveredAt() != null) {
            return QueryTrips.response(trips, trip);
        }
        if (statuses.stream().filter(status -> status.deliveredAt() == null).findFirst().orElseThrow().position() != position) {
            throw new InvalidStateTransitionException("Confirme primeiro a próxima parada do roteiro.");
        }
        var cargo = trip.plan().stops().get(position - 1).cargo().stream()
                .sorted(Comparator.comparing(item -> item.requestId())).toList();
        for (var item : cargo) {
            var request = lifecycle.lockRequest(item.requestId()).orElseThrow(TransportLifecycle::invalidState);
            var allocation = lifecycle.allocation(item.allocationId()).orElseThrow(TransportLifecycle::invalidState);
            if (request.getStatus() != RequestStatus.IN_TRANSIT || allocation.getStatus() != AllocationStatus.IN_TRANSIT) {
                throw TransportLifecycle.invalidState();
            }
            var bags = TransportLifecycle.validateBatch(lifecycle, request, allocation,
                    ReservationStatus.IN_TRANSIT, BloodBagStatus.IN_TRANSIT);
            request.setStatus(RequestStatus.DELIVERED);
            allocation.setStatus(AllocationStatus.DELIVERED);
            TransportLifecycle.activeItems(lifecycle, request.getId()).forEach(i -> i.setStatus(ReservationStatus.DELIVERED));
            bags.forEach(bag -> bag.setStatus(BloodBagStatus.DELIVERED));
        }
        var now = clock.now();
        trips.completeStop(id, position, trip.driverId(), now);
        if (position == statuses.size() && trip.plan().returnAt() == null) {
            trips.completeTrip(id, now);
        }
        return QueryTrips.response(trips, trips.find(id, false).orElseThrow());
    }

    @Transactional
    public TripResponse finishReturn(UUID id) {
        var trip = assigned(id);
        if (trip.plan().returnAt() == null || trips.statuses(id).stream().anyMatch(stop -> stop.deliveredAt() == null)) {
            throw new InvalidStateTransitionException("O retorno só pode ser confirmado após concluir as paradas de uma viagem com volta.");
        }
        if (trip.completedAt() == null) {
            trips.completeTrip(id, clock.now());
        }
        return QueryTrips.response(trips, trips.find(id, false).orElseThrow());
    }

    private Trip assigned(UUID id) {
        var user = users.current();
        return trips.find(id, true).filter(trip -> QueryTrips.driver(user, trip))
                .orElseThrow(() -> new ResourceNotFoundException("Viagem", id));
    }
}
