package com.hemovia.api.estoque.model.domain.evento;

import java.util.List;
import java.util.UUID;

// Evento de domínio publicado pelo Estoque quando a Alocação é confirmada; Requisições consome
public record ReservaConfirmada(UUID alocacaoId, UUID requisicaoId, UUID hemocentroId, List<UUID> bolsasReservadas) {

    public ReservaConfirmada {
        bolsasReservadas = List.copyOf(bolsasReservadas);
    }
}
