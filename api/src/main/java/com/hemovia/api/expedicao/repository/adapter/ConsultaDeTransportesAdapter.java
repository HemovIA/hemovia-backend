package com.hemovia.api.expedicao.repository.adapter;

import com.hemovia.api.expedicao.model.contrato.ConsultaDeTransportes;
import com.hemovia.api.expedicao.model.entity.Transport;
import com.hemovia.api.expedicao.repository.jpa.TransportRepository;
import com.hemovia.api.expedicao.repository.jpa.VehicleRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

// Implementa o contrato da Expedição com as tabelas do próprio contexto
@Repository
public class ConsultaDeTransportesAdapter implements ConsultaDeTransportes {
    private final TransportRepository transports;
    private final VehicleRepository vehicles;

    public ConsultaDeTransportesAdapter(TransportRepository transports, VehicleRepository vehicles) {
        this.transports = transports;
        this.vehicles = vehicles;
    }

    @Override
    public long transportesEmTransitoDaRequisicao(UUID requisicaoId) {
        return transports.countInTransitByRequestId(requisicaoId);
    }

    @Override
    public Optional<Transport> transporteDaAlocacao(UUID alocacaoId) {
        return transports.findByAllocationId(alocacaoId);
    }

    @Override
    public boolean veiculoExiste(UUID veiculoId) {
        return vehicles.existsById(veiculoId);
    }
}
