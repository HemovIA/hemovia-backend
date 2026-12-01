package com.hemovia.api.estoque.repository.adapter;

import com.hemovia.api.estoque.repository.port.RequestAllocationStore;
import com.hemovia.api.expedicao.model.algorithm.graph.Dijkstra;
import com.hemovia.api.expedicao.model.entity.DeliveryRoute;
import com.hemovia.api.expedicao.model.entity.RouteWaypoint;
import jakarta.persistence.EntityManager;
import com.hemovia.api.compartilhado.model.exception.ResourceNotFoundException;
import com.hemovia.api.estoque.model.entity.Allocation;
import com.hemovia.api.estoque.model.entity.AllocationItem;
import com.hemovia.api.estoque.model.entity.BloodBag;
import com.hemovia.api.requisicoes.model.entity.BloodRequest;
import com.hemovia.api.estoque.model.enums.BloodBagStatus;
import com.hemovia.api.compartilhado.model.enums.BloodComponent;
import com.hemovia.api.requisicoes.model.enums.RequestStatus;
import com.hemovia.api.estoque.repository.jpa.AllocationRepository;
import com.hemovia.api.estoque.repository.jpa.BloodBagRepository;
import com.hemovia.api.rede.repository.jpa.BloodCenterRepository;
import com.hemovia.api.requisicoes.repository.jpa.BloodRequestRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class RequestAllocationStoreAdapter implements RequestAllocationStore {
    private final BloodRequestRepository requests;
    private final BloodBagRepository bags;
    private final BloodCenterRepository centers;
    private final AllocationRepository allocations;
    private final EntityManager entityManager;

    public RequestAllocationStoreAdapter(BloodRequestRepository requests, BloodBagRepository bags,
                                         BloodCenterRepository centers, AllocationRepository allocations, EntityManager entityManager) {
        this.requests = requests;
        this.bags = bags;
        this.centers = centers;
        this.allocations = allocations;
        this.entityManager = entityManager;
    }

    @Override
    public Optional<BloodRequest> lockRequest(UUID requestId) {
        return requests.lockById(requestId);
    }

    @Override
    public List<BloodBag> lockEligibleBags(UUID centerId, BloodComponent component, LocalDate today) {
        centers.findActiveForUse(centerId).orElseThrow(() -> new ResourceNotFoundException("Hemocentro", centerId));
        var locked = bags.lockEligible(centerId, component, today);
        if (locked.isEmpty()) {
            return locked;
        }
        // Uma nova consulta após obter os bloqueios também enxerga reservas confirmadas durante a espera.
        var reserved = new HashSet<>(bags.findActivelyReservedIds(locked.stream().map(BloodBag::getId).toList()));
        return locked.stream()
                .filter(bag -> bag.getStatus() == BloodBagStatus.AVAILABLE && !reserved.contains(bag.getId()))
                .toList();
    }

    @Override
    public DeliveryRoute saveRoute(Allocation allocation, Dijkstra.Path path) {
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

    @Override
    public Allocation reserve(BloodRequest request, UUID centerId, List<BloodBag> selected) {
        var allocation = new Allocation();
        allocation.setRequest(request);
        allocation.setBloodCenter(centers.getReferenceById(centerId));
        for (var bag : selected) {
            bag.setStatus(BloodBagStatus.RESERVED);
            var item = new AllocationItem();
            item.setBloodBag(bag);
            allocation.addItem(item);
        }
        request.setStatus(RequestStatus.ALLOCATED);
        return allocations.save(allocation);
    }
}
