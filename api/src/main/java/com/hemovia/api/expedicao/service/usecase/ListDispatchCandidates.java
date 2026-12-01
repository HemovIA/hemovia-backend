package com.hemovia.api.expedicao.service.usecase;

import com.hemovia.api.expedicao.dto.internal.TripPlan.Candidate;
import com.hemovia.api.expedicao.dto.internal.TripPlan.Driver;

import com.hemovia.api.estoque.model.entity.Allocation;
import com.hemovia.api.identidade.model.entity.UserEntity;
import com.hemovia.api.estoque.model.enums.AllocationStatus;
import com.hemovia.api.estoque.model.enums.BloodBagStatus;
import com.hemovia.api.requisicoes.model.enums.RequestStatus;
import com.hemovia.api.estoque.model.enums.ReservationStatus;
import com.hemovia.api.identidade.model.enums.Role;
import com.hemovia.api.compartilhado.model.exception.InvalidDataException;
import com.hemovia.api.compartilhado.model.exception.InvalidStateTransitionException;
import com.hemovia.api.estoque.repository.jpa.AllocationRepository;
import com.hemovia.api.identidade.repository.jpa.SpringDataUserRepository;
import com.hemovia.api.compartilhado.service.port.output.CurrentUserProvider;
import com.hemovia.api.expedicao.service.usecase.CalculateDeliveryRoute;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListDispatchCandidates {
    private final AllocationRepository allocations;
    private final SpringDataUserRepository users;
    private final CurrentUserProvider currentUser;

    public ListDispatchCandidates(AllocationRepository allocations, SpringDataUserRepository users,
                                  CurrentUserProvider currentUser) {
        this.allocations = allocations;
        this.users = users;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public List<Candidate> execute() {
        return allocations.findByBloodCenter_IdAndStatus(centerId(), AllocationStatus.ALLOCATED).stream()
                .filter(ListDispatchCandidates::eligible).map(ListDispatchCandidates::candidate).toList();
    }

    @Transactional(readOnly = true)
    public List<Driver> drivers(UUID vehicleId) {
        centerId();
        return users.findByRoleAndVehicleIdAndActiveTrueOrderByName(Role.TRANSPORTADOR, vehicleId).stream()
                .map(user -> new Driver(user.getId(), user.getName())).toList();
    }

    UUID centerId() {
        var user = currentUser.current();
        if (!user.worksAtBloodCenter(user.bloodCenterId())) {
            throw new InvalidDataException("É necessário um vínculo com um hemocentro para planejar uma viagem.");
        }
        return user.bloodCenterId();
    }

    void validateDriver(UUID driverId, UUID vehicleId) {
        if (users.findById(driverId).filter(UserEntity::isActive)
                .filter(user -> user.getRole() == Role.TRANSPORTADOR && vehicleId.equals(user.getVehicleId())).isEmpty()) {
            throw new InvalidDataException("Selecione um motorista ativo vinculado ao veículo.");
        }
    }

    List<Allocation> selected(UUID centerId, List<UUID> ids) {
        if (new HashSet<>(ids).size() != ids.size()) {
            throw new InvalidDataException("Cada requisição deve ser selecionada uma única vez.");
        }
        return ids.stream().map(id -> allocations.findById(id)
                .filter(allocation -> centerId.equals(allocation.getBloodCenter().getId()))
                .filter(ListDispatchCandidates::eligible)
                .orElseThrow(() -> new InvalidStateTransitionException(
                        "A alocação " + id + " ficou indisponível. Revise a seleção."))).toList();
    }

    private static boolean eligible(Allocation allocation) {
        var request = allocation.getRequest();
        return allocation.getStatus() == AllocationStatus.ALLOCATED && request.getStatus() == RequestStatus.ALLOCATED
                && Objects.equals(request.getQuantity(), allocation.getItems().size()) && !allocation.getItems().isEmpty()
                && allocation.getItems().stream().allMatch(item -> {
                    var bag = item.getBloodBag();
                    return item.getStatus() == ReservationStatus.RESERVED && item.getReleasedAt() == null
                            && bag.getStatus() == BloodBagStatus.RESERVED && bag.getBloodCenter() != null
                            && allocation.getBloodCenter().getId().equals(bag.getBloodCenter().getId());
                });
    }

    static Candidate candidate(Allocation allocation) {
        var request = allocation.getRequest();
        var hospital = request.getHospital();
        var point = CalculateDeliveryRoute.location(hospital.getLatitude(), hospital.getLongitude(), "hospital " + hospital.getName());
        return new Candidate(allocation.getId(), request.getId(), hospital.getId(), hospital.getName(), hospital.getCity(), hospital.getDeliveryAddress(),
                point.latitude(), point.longitude(), request.getPriority(), request.getDeliveryDeadline(),
                allocation.getItems().stream().map(item -> item.getBloodBag().getId()).sorted().toList());
    }
}
