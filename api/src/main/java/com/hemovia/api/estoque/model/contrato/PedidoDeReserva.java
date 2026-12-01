package com.hemovia.api.estoque.model.contrato;

import com.hemovia.api.compartilhado.model.enums.BloodComponent;
import com.hemovia.api.compartilhado.model.enums.BloodType;
import com.hemovia.api.compartilhado.model.enums.RhFactor;

import java.util.UUID;

// O que Requisições informa ao Estoque para reservar: só identificadores e valores, nunca a entidade
public record PedidoDeReserva(UUID requisicaoId, UUID hemocentroId, BloodComponent hemocomponente,
                              BloodType grupoAbo, RhFactor fatorRh, int quantidade) {
}
