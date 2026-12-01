package com.hemovia.api.requisicoes.model.contrato;

import com.hemovia.api.requisicoes.model.entity.BloodRequest;

import java.util.Optional;
import java.util.UUID;

// Contrato publicado pelo contexto Requisições para quem precisa travar o pedido na mesma transação
public interface ConsultaDeRequisicoes {

    Optional<BloodRequest> bloquearRequisicao(UUID id);
}
