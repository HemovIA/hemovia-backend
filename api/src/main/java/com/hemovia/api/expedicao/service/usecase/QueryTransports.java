package com.hemovia.api.expedicao.service.usecase;

import com.hemovia.api.compartilhado.dto.response.PageResponse;
import com.hemovia.api.expedicao.dto.response.TransportDetailsResponse;
import com.hemovia.api.expedicao.dto.response.TransportSummaryResponse;
import com.hemovia.api.expedicao.dto.internal.TransportQuery;
import com.hemovia.api.compartilhado.dto.request.QueryPage;
import com.hemovia.api.expedicao.model.entity.Transport;
import com.hemovia.api.compartilhado.model.exception.ResourceNotFoundException;
import com.hemovia.api.expedicao.repository.port.TransportQueryStore;
import com.hemovia.api.compartilhado.service.port.output.CurrentUserProvider;
import com.hemovia.api.requisicoes.service.usecase.QueryBloodRequests;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
@Service
public class QueryTransports {
    private final TransportQueryStore store;
    private final CurrentUserProvider currentUser;
    public QueryTransports(TransportQueryStore store, CurrentUserProvider currentUser) { this.store=store; this.currentUser=currentUser; }
    @Transactional(readOnly=true)
    public PageResponse<TransportSummaryResponse> list(TransportQuery filter, QueryPage page) {
        var found=store.find(filter,currentUser.current(),page.page(),page.size());
        return PageResponse.of(found.getContent().stream().map(QueryTransports::summary).toList(),page.page(),page.size(),found.getTotalElements());
    }
    @Transactional(readOnly=true)
    public TransportDetailsResponse detail(UUID id) {
        var found=store.find(new TransportQuery(id,null,null,null),currentUser.current(),0,1);
        var t=found.getContent().stream().findFirst().orElseThrow(() -> new ResourceNotFoundException("Transporte",id));
        return new TransportDetailsResponse(summary(t), QueryBloodRequests.route(t.getRoute()), t.getAllocation().getItems().stream().map(i -> i.getBloodBag().getId()).toList());
    }
    private static TransportSummaryResponse summary(Transport t) {
        var a=t.getAllocation();
        return new TransportSummaryResponse(t.getId(),a.getId(),a.getRequest().getId(),t.getRoute().getId(),t.getVehicle().getId(),t.getStatus(),t.getStartedAt(),t.getCompletedAt(),a.getRequest().getHospital().getId(),a.getBloodCenter().getId());
    }
}
