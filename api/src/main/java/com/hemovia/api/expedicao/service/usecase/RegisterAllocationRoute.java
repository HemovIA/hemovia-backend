package com.hemovia.api.expedicao.service.usecase;

import com.hemovia.api.compartilhado.model.exception.ResourceNotFoundException;
import com.hemovia.api.estoque.model.contrato.ConsultaDeReservas;
import com.hemovia.api.expedicao.model.algorithm.graph.Dijkstra;
import com.hemovia.api.expedicao.model.entity.DeliveryRoute;
import com.hemovia.api.expedicao.repository.port.DeliveryRouteStore;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

// Expedição registra a Rota da carga reservada; a alocação chega do Estoque pelo contrato publicado
@Service
public class RegisterAllocationRoute {
    private final ConsultaDeReservas reservas;
    private final DeliveryRouteStore routes;

    public RegisterAllocationRoute(ConsultaDeReservas reservas, DeliveryRouteStore routes) {
        this.reservas = reservas;
        this.routes = routes;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public DeliveryRoute execute(UUID allocationId, Dijkstra.Path path) {
        var allocation = reservas.alocacao(allocationId)
                .orElseThrow(() -> new ResourceNotFoundException("Alocação", allocationId));
        return routes.save(allocation, path);
    }
}
