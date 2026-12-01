package com.hemovia.api.requisicoes.service.usecase;

import com.hemovia.api.compartilhado.model.enums.BloodComponent;
import com.hemovia.api.compartilhado.model.exception.InvalidDataException;
import com.hemovia.api.compartilhado.model.exception.InvalidStateTransitionException;
import com.hemovia.api.compartilhado.model.exception.ResourceNotFoundException;
import com.hemovia.api.compartilhado.service.port.output.CurrentUserProvider;
import com.hemovia.api.estoque.model.contrato.PedidoDeReserva;
import com.hemovia.api.estoque.model.contrato.ReservaDeBolsas;
import com.hemovia.api.expedicao.dto.response.RouteResponse;
import com.hemovia.api.expedicao.service.usecase.CalculateDeliveryRoute;
import com.hemovia.api.expedicao.service.usecase.PreviewDeliveryRoute;
import com.hemovia.api.expedicao.service.usecase.RegisterAllocationRoute;
import com.hemovia.api.requisicoes.dto.response.AllocationResponse;
import com.hemovia.api.requisicoes.model.contrato.ConsultaDeRequisicoes;
import com.hemovia.api.requisicoes.model.enums.RequestStatus;
import com.hemovia.api.requisicoes.model.exception.RequestAlreadyProcessedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/*
Alocar uma requisição (POOUS06). Requisições governa o estado do pedido e pede a reserva ao Estoque pelo
contrato ReservaDeBolsas; quem escolhe as bolsas é o agregado Alocacao. O estado ALLOCATED chega pelo
evento ReservaConfirmada, e a Expedição calcula e registra a rota, tudo na mesma transação.
*/
@Service
public class AllocateBloodRequest {
    private final ConsultaDeRequisicoes requests;
    private final ReservaDeBolsas reservaDeBolsas;
    private final CurrentUserProvider currentUser;
    private final CalculateDeliveryRoute calculateRoute;
    private final RegisterAllocationRoute registerRoute;

    public AllocateBloodRequest(ConsultaDeRequisicoes requests, ReservaDeBolsas reservaDeBolsas,
                                CurrentUserProvider currentUser, CalculateDeliveryRoute calculateRoute,
                                RegisterAllocationRoute registerRoute) {
        this.requests = requests;
        this.reservaDeBolsas = reservaDeBolsas;
        this.currentUser = currentUser;
        this.calculateRoute = calculateRoute;
        this.registerRoute = registerRoute;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public AllocationResponse execute(UUID requestId) {
        var user = currentUser.current();
        if (!user.worksAtBloodCenter(user.bloodCenterId())) {
            throw new InvalidDataException("É necessário um vínculo com um hemocentro para alocar a requisição.");
        }
        var request = requests.bloquearRequisicao(requestId).orElseThrow(() -> new ResourceNotFoundException("Requisição", requestId));
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new RequestAlreadyProcessedException();
        }
        if (request.getComponent() != BloodComponent.RED_BLOOD_CELLS) {
            throw new InvalidStateTransitionException("Somente requisições de hemácias podem ser alocadas.");
        }

        var reserva = reservaDeBolsas.reservar(new PedidoDeReserva(requestId, user.bloodCenterId(),
                request.getComponent(), request.getBloodType(), request.getRhFactor(), request.getQuantity()));
        var path = calculateRoute.execute(user.bloodCenterId(), request.getHospital().getId(),
                request.getComponent(), request.getDeliveryDeadline());
        var route = registerRoute.execute(reserva.alocacaoId(), path);
        var routeResponse = new RouteResponse(route.getId(), path.nodeIds(), path.distanceKm(),
                path.durationSeconds(), PreviewDeliveryRoute.geometry(path));
        return new AllocationResponse(reserva.alocacaoId(), requestId, request.getStatus(),
                reserva.bolsasReservadas(), routeResponse);
    }
}
