package com.hemovia.api.estoque.repository.adapter;

import com.hemovia.api.estoque.model.contrato.ConsultaDeReservas;
import com.hemovia.api.estoque.model.entity.Allocation;
import com.hemovia.api.estoque.model.entity.AllocationItem;
import com.hemovia.api.estoque.model.entity.BloodBag;
import com.hemovia.api.estoque.model.enums.AllocationStatus;
import com.hemovia.api.estoque.repository.jpa.AllocationItemRepository;
import com.hemovia.api.estoque.repository.jpa.AllocationRepository;
import com.hemovia.api.estoque.repository.jpa.BloodBagRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Implementa o contrato do Estoque com as tabelas do próprio contexto
@Repository
public class ConsultaDeReservasAdapter implements ConsultaDeReservas {
    private final AllocationRepository allocations;
    private final AllocationItemRepository items;
    private final BloodBagRepository bags;

    public ConsultaDeReservasAdapter(AllocationRepository allocations, AllocationItemRepository items, BloodBagRepository bags) {
        this.allocations = allocations;
        this.items = items;
        this.bags = bags;
    }

    @Override
    public Optional<Allocation> alocacao(UUID id) {
        return allocations.findById(id);
    }

    @Override
    public Optional<UUID> requisicaoDaAlocacao(UUID alocacaoId) {
        return allocations.findRequestId(alocacaoId);
    }

    @Override
    public List<Allocation> alocacoesDaRequisicao(UUID requisicaoId) {
        return allocations.findByRequestId(requisicaoId);
    }

    @Override
    public List<Allocation> alocacoesDoHemocentro(UUID hemocentroId, AllocationStatus estado) {
        return allocations.findByBloodCenter_IdAndStatus(hemocentroId, estado);
    }

    @Override
    public List<AllocationItem> itensDeReservaDaRequisicao(UUID requisicaoId) {
        return items.findByRequestId(requisicaoId);
    }

    @Override
    public long outrasReservasAtivas(List<UUID> bolsas, UUID requisicaoId) {
        return items.countOtherActiveReservations(bolsas, requisicaoId);
    }

    @Override
    public List<BloodBag> bloquearBolsas(List<UUID> ids) {
        return bags.lockByIds(ids);
    }
}
