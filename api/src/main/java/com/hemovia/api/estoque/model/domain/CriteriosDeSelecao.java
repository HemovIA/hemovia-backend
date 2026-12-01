package com.hemovia.api.estoque.model.domain;

import com.hemovia.api.compartilhado.model.enums.BloodComponent;

import java.time.LocalDate;

// Critérios de Seleção: hemocomponente, tipo do receptor e data de referência usados para escolher as bolsas
public record CriteriosDeSelecao(BloodComponent hemocomponente, TipoSanguineo tipoDoReceptor, LocalDate dataDeReferencia) {

    public CriteriosDeSelecao {
        if (hemocomponente == null || tipoDoReceptor == null || dataDeReferencia == null) {
            throw new IllegalArgumentException("Os critérios de seleção exigem hemocomponente, tipo do receptor e data de referência.");
        }
    }
}
