package com.hemovia.api.expedicao.repository.port;

import com.hemovia.api.estoque.model.entity.Allocation;
import com.hemovia.api.expedicao.model.algorithm.graph.Dijkstra;
import com.hemovia.api.expedicao.model.entity.DeliveryRoute;

// Persistência da Rota calculada para a carga de uma alocação
public interface DeliveryRouteStore {
    DeliveryRoute save(Allocation allocation, Dijkstra.Path path);
}
