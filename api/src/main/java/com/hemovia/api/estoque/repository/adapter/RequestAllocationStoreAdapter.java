package com.hemovia.api.estoque.repository.adapter;

import com.hemovia.api.compartilhado.model.enums.BloodComponent;
import com.hemovia.api.compartilhado.model.exception.ResourceNotFoundException;
import com.hemovia.api.estoque.model.domain.Alocacao;
import com.hemovia.api.estoque.model.entity.Allocation;
import com.hemovia.api.estoque.model.entity.AllocationItem;
import com.hemovia.api.estoque.model.entity.BloodBag;
import com.hemovia.api.estoque.model.enums.BloodBagStatus;
import com.hemovia.api.estoque.repository.jpa.AllocationRepository;
import com.hemovia.api.estoque.repository.jpa.BloodBagRepository;
import com.hemovia.api.estoque.repository.port.RequestAllocationStore;
import com.hemovia.api.rede.model.contrato.RedeDeAtendimento;
import com.hemovia.api.requisicoes.model.entity.BloodRequest;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
public class RequestAllocationStoreAdapter implements RequestAllocationStore {
    private final BloodBagRepository bags;
    private final AllocationRepository allocations;
    private final RedeDeAtendimento rede;
    private final EntityManager entityManager;

    public RequestAllocationStoreAdapter(BloodBagRepository bags, AllocationRepository allocations,
                                         RedeDeAtendimento rede, EntityManager entityManager) {
        this.bags = bags;
        this.allocations = allocations;
        this.rede = rede;
        this.entityManager = entityManager;
    }

    @Override
    public List<BloodBag> lockEligibleBags(UUID centerId, BloodComponent component, LocalDate today) {
        rede.hemocentroAtivo(centerId).orElseThrow(() -> new ResourceNotFoundException("Hemocentro", centerId));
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
    public Allocation reserve(Alocacao alocacao, List<BloodBag> lockedBags) {
        var porId = lockedBags.stream().collect(Collectors.toMap(BloodBag::getId, Function.identity()));
        var allocation = new Allocation();
        // A Requisição pertence a outro contexto: a Alocação guarda só a referência pelo ID
        allocation.setRequest(entityManager.getReference(BloodRequest.class, alocacao.requisicaoId()));
        allocation.setBloodCenter(rede.referenciaDoHemocentro(alocacao.hemocentroId()));
        for (UUID bolsa : alocacao.bolsasReservadas()) {
            var bag = porId.get(bolsa);
            bag.setStatus(BloodBagStatus.RESERVED);
            var item = new AllocationItem();
            item.setBloodBag(bag);
            allocation.addItem(item);
        }
        return allocations.save(allocation);
    }
}
