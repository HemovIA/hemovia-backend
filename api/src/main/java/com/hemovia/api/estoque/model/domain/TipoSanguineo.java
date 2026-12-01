package com.hemovia.api.estoque.model.domain;

import com.hemovia.api.estoque.model.algorithm.compatibility.BloodCompatibility;
import com.hemovia.api.compartilhado.model.enums.BloodType;
import com.hemovia.api.compartilhado.model.enums.RhFactor;

// Tipo Sanguíneo: grupo ABO e fator Rh; responde se pode doar para um receptor
public record TipoSanguineo(BloodType grupoAbo, RhFactor fatorRh) {

    public TipoSanguineo {
        if (grupoAbo == null || fatorRh == null) {
            throw new IllegalArgumentException("O tipo sanguíneo exige grupo ABO e fator Rh.");
        }
    }

    public static TipoSanguineo of(BloodType grupoAbo, RhFactor fatorRh) {
        return new TipoSanguineo(grupoAbo, fatorRh);
    }

    // Compatibilidade ABO/Rh de doador (esta bolsa) para receptor
    public boolean podeDoarPara(TipoSanguineo receptor) {
        return BloodCompatibility.canTransfuse(grupoAbo, rhPositivo(), receptor.grupoAbo, receptor.rhPositivo());
    }

    private boolean rhPositivo() {
        return fatorRh == RhFactor.POSITIVE;
    }

    @Override
    public String toString() {
        return grupoAbo.name() + (rhPositivo() ? "+" : "-");
    }
}
