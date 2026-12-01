package com.hemovia.api.expedicao.repository.adapter;

import com.hemovia.api.estoque.model.entity.Allocation;
import com.hemovia.api.expedicao.model.algorithm.graph.Dijkstra;
import com.hemovia.api.expedicao.model.entity.DeliveryRoute;
import com.hemovia.api.expedicao.model.entity.RouteWaypoint;
import com.hemovia.api.expedicao.repository.port.DeliveryRouteStore;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

// Grava a rota da expedição e o vínculo dela com a alocação confirmada
@Repository
public class DeliveryRouteStoreAdapter implements DeliveryRouteStore {
    private final EntityManager entityManager;

    public DeliveryRouteStoreAdapter(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public DeliveryRoute save(Allocation allocation, Dijkstra.Path path) {
        var route = new DeliveryRoute();
        route.setOrigin(allocation.getBloodCenter());
        route.setDestination(allocation.getRequest().getHospital());
        route.setDistanceKm(path.distanceKm());
        route.setEstimatedDurationSeconds(path.durationSeconds());
        route.getNodeIds().addAll(path.nodeIds());
        for (var edge : path.edges()) {
            for (var point : edge.geometry()) {
                var waypoints = route.getWaypoints();
                if (!waypoints.isEmpty()) {
                    var last = waypoints.get(waypoints.size() - 1);
                    if (last.getLatitude().equals(point.latitude()) && last.getLongitude().equals(point.longitude())) continue;
                }
                var waypoint = new RouteWaypoint();
                waypoint.setLatitude(point.latitude());
                waypoint.setLongitude(point.longitude());
                route.addWaypoint(waypoint);
            }
        }
        entityManager.persist(route);
        allocation.setRoute(route);
        return route;
    }
}
