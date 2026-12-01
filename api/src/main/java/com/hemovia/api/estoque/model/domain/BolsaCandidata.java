package com.hemovia.api.estoque.model.domain;

import com.hemovia.api.compartilhado.model.enums.BloodComponent;

import java.util.UUID;

// Bolsa oferecida à alocação; a Bolsa tem identidade própria e entra no agregado só pelo ID
public record BolsaCandidata(UUID id, UUID hemocentroId, BloodComponent hemocomponente, TipoSanguineo tipo,
                             Validade validade, boolean disponivel) {

    public BolsaCandidata {
        if (id == null || hemocentroId == null || hemocomponente == null || tipo == null || validade == null) {
            throw new IllegalArgumentException("A bolsa candidata exige identificação, hemocentro, hemocomponente, tipo e validade.");
        }
    }
}
