package com.hemovia.api.expedicao.repository.adapter;

import com.hemovia.api.estoque.model.entity.Allocation;
import com.hemovia.api.estoque.model.entity.AllocationItem;
import com.hemovia.api.estoque.model.entity.BloodBag;
import com.hemovia.api.requisicoes.model.entity.BloodRequest;
import com.hemovia.api.expedicao.model.entity.Transport;
import com.hemovia.api.expedicao.model.entity.Vehicle;
import com.hemovia.api.expedicao.model.enums.TransportStatus;

import com.hemovia.api.estoque.model.contrato.ConsultaDeReservas;

import com.hemovia.api.rede.model.contrato.RedeDeAtendimento;
import com.hemovia.api.requisicoes.model.contrato.ConsultaDeRequisicoes;
import com.hemovia.api.expedicao.repository.jpa.TransportRepository;
import com.hemovia.api.expedicao.repository.jpa.VehicleRepository;
import com.hemovia.api.expedicao.repository.port.TransportLifecycleStore;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class TransportLifecycleStoreAdapter implements TransportLifecycleStore {
    private final ConsultaDeReservas allocations;
    private final ConsultaDeReservas items;
    private final ConsultaDeReservas bags;
    private final RedeDeAtendimento centers;
    private final ConsultaDeRequisicoes requests;
    private final TransportRepository transports;
    private final VehicleRepository vehicles;
    private final TripStore trips;

    public TransportLifecycleStoreAdapter(ConsultaDeReservas allocations, ConsultaDeReservas items,
            ConsultaDeReservas bags, RedeDeAtendimento centers, ConsultaDeRequisicoes requests,
            TransportRepository transports, VehicleRepository vehicles, TripStore trips) {
        this.allocations = allocations;
        this.items = items;
        this.bags = bags;
        this.centers = centers;
        this.requests = requests;
        this.transports = transports;
        this.vehicles = vehicles;
        this.trips = trips;
    }

    @Override
    public Optional<UUID> allocationRequestId(UUID id) {
        return allocations.requisicaoDaAlocacao(id);
    }

    @Override
    public Optional<UUID> transportRequestId(UUID id) {
        return transports.findRequestId(id);
    }

    @Override
    public Optional<BloodRequest> lockRequest(UUID id) {
        return requests.bloquearRequisicao(id);
    }

    @Override
    public Optional<Allocation> allocation(UUID id) {
        return allocations.alocacao(id);
    }

    @Override
    public Optional<Transport> transport(UUID id) {
        return transports.findById(id);
    }

    @Override
    public boolean lockActiveCenter(UUID id) {
        return centers.hemocentroAtivo(id).isPresent();
    }

    @Override
    public Optional<Vehicle> lockVehicle(UUID id) {
        return vehicles.lockById(id);
    }

    @Override
    public List<BloodBag> lockBags(List<UUID> ids) {
        return ids.isEmpty() ? List.of() : bags.bloquearBolsas(ids);
    }

    @Override
    public List<Allocation> allocations(UUID requestId) {
        return allocations.alocacoesDaRequisicao(requestId);
    }

    @Override
    public List<AllocationItem> items(UUID requestId) {
        return items.itensDeReservaDaRequisicao(requestId);
    }

    @Override
    public boolean otherReservations(List<UUID> ids, UUID requestId) {
        return !ids.isEmpty() && items.outrasReservasAtivas(ids, requestId) > 0;
    }

    @Override
    public boolean allocationHasTransport(UUID allocationId) {
        return transports.existsByAllocationId(allocationId);
    }

    @Override
    public boolean vehicleInTransit(UUID vehicleId) {
        return transports.existsByVehicleIdAndStatus(vehicleId, TransportStatus.IN_TRANSIT) || trips.vehicleInUse(vehicleId);
    }

    @Override
    public Transport save(Transport transport) {
        return transports.save(transport);
    }

}
