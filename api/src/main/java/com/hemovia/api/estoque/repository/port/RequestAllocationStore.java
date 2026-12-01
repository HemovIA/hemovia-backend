package com.hemovia.api.estoque.repository.port;

import com.hemovia.api.compartilhado.model.enums.BloodComponent;
import com.hemovia.api.estoque.model.domain.Alocacao;
import com.hemovia.api.estoque.model.entity.Allocation;
import com.hemovia.api.estoque.model.entity.BloodBag;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

// Persistência da Alocação no contexto Estoque: trava as bolsas elegíveis e grava o agregado confirmado
public interface RequestAllocationStore {
    List<BloodBag> lockEligibleBags(UUID centerId, BloodComponent component, LocalDate today);

    // Grava a alocação confirmada pela raiz e marca as bolsas reservadas, na transação de quem chamou
    Allocation reserve(Alocacao alocacao, List<BloodBag> lockedBags);
}
