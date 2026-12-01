package com.hemovia.api.estoque.model.domain;

import java.util.Objects;
import java.util.UUID;

// Item de Reserva: entidade interna da Alocação, com identidade própria e a referência da bolsa reservada
public final class ItemDeReserva {

    private final UUID id;
    private final UUID bolsaId;

    // Só a raiz Alocacao cria itens, por isso o construtor é visível apenas no pacote
    ItemDeReserva(UUID id, UUID bolsaId) {
        this.id = Objects.requireNonNull(id, "id");
        this.bolsaId = Objects.requireNonNull(bolsaId, "bolsaId");
    }

    public UUID id() {
        return id;
    }

    public UUID bolsaId() {
        return bolsaId;
    }

    @Override
    public boolean equals(Object outro) {
        return outro instanceof ItemDeReserva item && item.id.equals(id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
