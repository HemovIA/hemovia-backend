package com.hemovia.api.requisicoes.service.usecase;

import com.hemovia.api.requisicoes.dto.response.AllocationResponse;
import com.hemovia.api.expedicao.dto.response.RouteResponse;
import com.hemovia.api.expedicao.service.usecase.CalculateDeliveryRoute;
import com.hemovia.api.expedicao.service.usecase.PreviewDeliveryRoute;
import com.hemovia.api.compartilhado.service.port.output.ClockProvider;
import com.hemovia.api.compartilhado.service.port.output.CurrentUserProvider;
import com.hemovia.api.estoque.repository.port.RequestAllocationStore;
import com.hemovia.api.estoque.model.algorithm.compatibility.BloodCompatibility;
import com.hemovia.api.estoque.model.algorithm.priority.FefoQueue;
import com.hemovia.api.estoque.model.exception.InsufficientInventoryException;
import com.hemovia.api.compartilhado.model.exception.InvalidDataException;
import com.hemovia.api.compartilhado.model.exception.InvalidStateTransitionException;
import com.hemovia.api.requisicoes.model.exception.RequestAlreadyProcessedException;
import com.hemovia.api.compartilhado.model.exception.ResourceNotFoundException;
import com.hemovia.api.estoque.model.entity.BloodBag;
import com.hemovia.api.compartilhado.model.enums.BloodComponent;
import com.hemovia.api.requisicoes.model.enums.RequestStatus;
import com.hemovia.api.compartilhado.model.enums.RhFactor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.UUID;

@Service
public class AllocateBloodRequest {
    private final RequestAllocationStore store;
    private final CurrentUserProvider currentUser;
    private final ClockProvider clock;
    private final CalculateDeliveryRoute calculateRoute;

    public AllocateBloodRequest(RequestAllocationStore store, CurrentUserProvider currentUser, ClockProvider clock, CalculateDeliveryRoute calculateRoute) {
        this.store = store;
        this.currentUser = currentUser;
        this.clock = clock;
        this.calculateRoute = calculateRoute;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public AllocationResponse execute(UUID requestId) {
        var user = currentUser.current();
        if (!user.worksAtBloodCenter(user.bloodCenterId())) {
            throw new InvalidDataException("É necessário um vínculo com um hemocentro para alocar a requisição.");
        }
        var request = store.lockRequest(requestId).orElseThrow(() -> new ResourceNotFoundException("Requisição", requestId));
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new RequestAlreadyProcessedException();
        }
        if (request.getComponent() != BloodComponent.RED_BLOOD_CELLS) {
            throw new InvalidStateTransitionException("Somente requisições de hemácias podem ser alocadas.");
        }

        var today = clock.now().atZone(ZoneOffset.UTC).toLocalDate();
        boolean recipientRhPositive = request.getRhFactor() == RhFactor.POSITIVE;
        var compatible = store.lockEligibleBags(user.bloodCenterId(), request.getComponent(), today).stream()
                .filter(bag -> BloodCompatibility.canTransfuse(bag.getBloodTypeEnum(),
                        bag.getRhFactor() == RhFactor.POSITIVE, request.getBloodType(), recipientRhPositive))
                .toList();
        var queue = FefoQueue.prepare(compatible, today);
        int quantity = request.getQuantity();
        if (queue.size() < quantity) {
            throw new InsufficientInventoryException();
        }

        var selected = new ArrayList<BloodBag>(quantity);
        for (int i = 0; i < quantity; i++) {
            selected.add(queue.remove());
        }
        var allocation = store.reserve(request, user.bloodCenterId(), selected);
        var path = calculateRoute.execute(user.bloodCenterId(), request.getHospital().getId(),
                request.getComponent(), request.getDeliveryDeadline());
        var route = store.saveRoute(allocation, path);
        var routeResponse = new RouteResponse(route.getId(), path.nodeIds(), path.distanceKm(),
                path.durationSeconds(), PreviewDeliveryRoute.geometry(path));
        return new AllocationResponse(allocation.getId(), requestId, request.getStatus(),
                selected.stream().map(BloodBag::getId).toList(), routeResponse);
    }
}
