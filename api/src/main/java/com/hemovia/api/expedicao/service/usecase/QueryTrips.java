package com.hemovia.api.expedicao.service.usecase;

import com.hemovia.api.expedicao.dto.response.TripResponse;
import com.hemovia.api.identidade.model.AuthenticatedUser;
import com.hemovia.api.identidade.model.enums.Role;
import com.hemovia.api.compartilhado.model.exception.ResourceNotFoundException;
import com.hemovia.api.expedicao.repository.adapter.TripStore;
import com.hemovia.api.expedicao.repository.adapter.TripStore.Trip;
import com.hemovia.api.compartilhado.service.port.output.CurrentUserProvider;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QueryTrips {
    private final TripStore trips;
    private final CurrentUserProvider users;

    public QueryTrips(TripStore trips, CurrentUserProvider users) {
        this.trips = trips;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<TripResponse> list() {
        var user = users.current();
        if (user.role() == Role.TRANSPORTADOR) {
            return trips.list(user.userId(), true).stream().map(trip -> response(trips, trip)).toList();
        }
        if (user.worksAtBloodCenter(user.bloodCenterId())) {
            return trips.list(user.bloodCenterId(), false).stream().map(trip -> response(trips, trip)).toList();
        }
        return List.of();
    }

    @Transactional(readOnly = true)
    public TripResponse find(UUID id) {
        var user = users.current();
        var trip = trips.find(id, false).filter(value -> driver(user, value) || user.worksAtBloodCenter(value.centerId()))
                .orElseThrow(() -> new ResourceNotFoundException("Viagem", id));
        return response(trips, trip);
    }

    static TripResponse response(TripStore trips, Trip trip) {
        var stops = trips.statuses(trip.id()).stream()
                .map(stop -> new TripResponse.StopStatus(stop.position(), stop.deliveredAt())).toList();
        String state = trip.completedAt() != null ? "COMPLETED"
                : stops.stream().allMatch(stop -> stop.deliveredAt() != null) ? "RETURNING" : "IN_TRANSIT";
        return new TripResponse(trip.id(), trip.vehicleId(), trip.driverId(), trip.startedAt(), trip.completedAt(),
                trip.plan(), stops, state, trip.centerName(), trip.centerLatitude(), trip.centerLongitude());
    }

    static boolean driver(AuthenticatedUser user, Trip trip) {
        return user.role() == Role.TRANSPORTADOR && trip.driverId().equals(user.userId());
    }
}
