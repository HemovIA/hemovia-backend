package com.hemovia.api.requisicoes.repository.adapter;

import com.hemovia.api.estoque.model.entity.Allocation;
import com.hemovia.api.estoque.model.entity.AllocationItem;
import com.hemovia.api.estoque.model.entity.BloodBag;
import com.hemovia.api.requisicoes.model.entity.BloodRequest;

import com.hemovia.api.estoque.model.contrato.ConsultaDeReservas;

import com.hemovia.api.requisicoes.repository.jpa.BloodRequestRepository;
import com.hemovia.api.expedicao.model.contrato.ConsultaDeTransportes;
import com.hemovia.api.requisicoes.repository.port.RequestCancellationStore;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class RequestCancellationStoreAdapter implements RequestCancellationStore {
    private final BloodRequestRepository requests;
    private final ConsultaDeReservas allocations;
    private final ConsultaDeReservas items;
    private final ConsultaDeReservas bags;
    private final ConsultaDeTransportes transports;

    public RequestCancellationStoreAdapter(BloodRequestRepository requests, ConsultaDeReservas allocations,
            ConsultaDeReservas items, ConsultaDeReservas bags, ConsultaDeTransportes transports) {
        this.requests = requests;
        this.allocations = allocations;
        this.items = items;
        this.bags = bags;
        this.transports = transports;
    }

    @Override
    public Optional<BloodRequest> lockRequest(UUID requestId) {
        return requests.lockById(requestId);
    }

    @Override
    public List<Allocation> findAllocations(UUID requestId) {
        return allocations.alocacoesDaRequisicao(requestId);
    }

    @Override
    public List<AllocationItem> findItems(UUID requestId) {
        return items.itensDeReservaDaRequisicao(requestId);
    }

    @Override
    public List<BloodBag> lockBags(List<UUID> ids) {
        return ids.isEmpty() ? List.of() : bags.bloquearBolsas(ids);
    }

    @Override
    public boolean hasInTransitTransport(UUID requestId) {
        return transports.transportesEmTransitoDaRequisicao(requestId) > 0;
    }

    @Override
    public boolean hasOtherActiveReservations(List<UUID> ids, UUID requestId) {
        return !ids.isEmpty() && items.outrasReservasAtivas(ids, requestId) > 0;
    }
}
