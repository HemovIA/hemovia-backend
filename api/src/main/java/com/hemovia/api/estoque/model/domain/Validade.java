package com.hemovia.api.estoque.model.domain;

import java.time.LocalDate;

// Validade: data-limite da bolsa; a bolsa só pode ser alocada se vencer depois da data de referência
public record Validade(LocalDate data) implements Comparable<Validade> {

    public Validade {
        if (data == null) {
            throw new IllegalArgumentException("A validade exige uma data.");
        }
    }

    public boolean vencidaEm(LocalDate referencia) {
        return !data.isAfter(referencia);
    }

    @Override
    public int compareTo(Validade outra) {
        return data.compareTo(outra.data);
    }
}
