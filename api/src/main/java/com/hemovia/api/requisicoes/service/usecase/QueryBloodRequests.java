package com.hemovia.api.requisicoes.service.usecase;


import com.hemovia.api.compartilhado.dto.response.PageResponse;
import com.hemovia.api.expedicao.model.entity.DeliveryRoute;
import com.hemovia.api.expedicao.model.entity.Transport;
import com.hemovia.api.requisicoes.dto.response.BloodRequestDetailsResponse;
import com.hemovia.api.requisicoes.dto.response.BloodRequestSummaryResponse;
import com.hemovia.api.requisicoes.model.entity.BloodRequest;
import com.hemovia.api.requisicoes.dto.internal.RequestQuery;
import com.hemovia.api.compartilhado.dto.request.QueryPage;
import com.hemovia.api.compartilhado.model.exception.ResourceNotFoundException;
import com.hemovia.api.estoque.model.contrato.ConsultaDeReservas;
import com.hemovia.api.expedicao.model.contrato.ConsultaDeTransportes;
import com.hemovia.api.requisicoes.repository.port.BloodRequestQueryStore;
import com.hemovia.api.compartilhado.service.port.output.CurrentUserProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class QueryBloodRequests {
    private final BloodRequestQueryStore store;
    private final ConsultaDeReservas allocations;
    private final ConsultaDeTransportes transports;
    private final CurrentUserProvider currentUser;
    public QueryBloodRequests(BloodRequestQueryStore store, ConsultaDeReservas allocations, ConsultaDeTransportes transports, CurrentUserProvider currentUser) {
        this.store = store; this.allocations = allocations; this.transports = transports; this.currentUser = currentUser;
    }
    @Transactional(readOnly = true)
    public PageResponse<BloodRequestSummaryResponse> list(RequestQuery filter, QueryPage page) {
        var found = store.find(filter, currentUser.current(), page.page(), page.size());
        return PageResponse.of(found.getContent().stream().map(QueryBloodRequests::summary).toList(), page.page(), page.size(), found.getTotalElements());
    }
    @Transactional(readOnly = true)
    public BloodRequestDetailsResponse detail(UUID id) {
        var found = store.find(new RequestQuery(id, null, null, null, null, null, null), currentUser.current(), 0, 1);
        var request = found.getContent().stream().findFirst().orElseThrow(() -> new ResourceNotFoundException("Requisição", id));
        var details = allocations.alocacoesDaRequisicao(id).stream().map(a -> new BloodRequestDetailsResponse.AllocationDetails(
                a.getId(), a.getBloodCenter().getId(), a.getStatus(), a.getCreatedAt(), a.getUpdatedAt(),
                a.getItems().stream().map(i -> new BloodRequestDetailsResponse.BagDetails(i.getBloodBag().getId(), i.getStatus())).toList(),
                route(a.getRoute()), transports.transporteDaAlocacao(a.getId()).map(Transport::getId).orElse(null))).toList();
        return new BloodRequestDetailsResponse(summary(request), details);
    }
    public static BloodRequestSummaryResponse summary(BloodRequest r) {
        return new BloodRequestSummaryResponse(r.getId(), r.getHospital().getId(), r.getHospital().getName(), r.getBloodType(),
                r.getRhFactor(), r.getComponent(), r.getQuantity(), r.getPriority(), r.getDeliveryDeadline(), r.getStatus(), r.getCreatedAt(), r.getUpdatedAt());
    }
    public static BloodRequestDetailsResponse.StoredRoute route(DeliveryRoute r) {
        if (r == null) return null;
        return new BloodRequestDetailsResponse.StoredRoute(r.getId(), r.getDistanceKm(), r.getEstimatedDurationSeconds(),
                List.copyOf(r.getNodeIds()), r.getWaypoints().stream().map(w -> List.of(w.getLongitude(), w.getLatitude())).toList());
    }
}
