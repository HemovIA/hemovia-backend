package com.hemovia.api.estoque.service.usecase;

import com.hemovia.api.rede.model.entity.BloodCenter;
import com.hemovia.api.doacao.model.entity.Person;
import com.hemovia.api.rede.model.contrato.RedeDeAtendimento;
import com.hemovia.api.doacao.model.contrato.CadastroDePessoas;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class InventoryLinks {
    private final CadastroDePessoas people;
    private final RedeDeAtendimento centers;

    public InventoryLinks(CadastroDePessoas people, RedeDeAtendimento centers) {
        this.people = people;
        this.centers = centers;
    }

    Person resolvePerson(UUID id) {
        return id == null ? null : people.pessoa(id)
                .orElseThrow(() -> new EntityNotFoundException("Person not found: " + id));
    }

    BloodCenter resolveBloodCenter(UUID id, BloodCenter existing) {
        if (id == null) return null;
        if (existing != null && id.equals(existing.getId())) return existing;
        return centers.hemocentroAtivo(id)
                .orElseThrow(() -> new EntityNotFoundException("Blood center not found: " + id));
    }
}
