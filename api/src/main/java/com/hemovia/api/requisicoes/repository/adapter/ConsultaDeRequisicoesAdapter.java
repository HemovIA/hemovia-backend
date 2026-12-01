package com.hemovia.api.requisicoes.repository.adapter;

import com.hemovia.api.requisicoes.model.contrato.ConsultaDeRequisicoes;
import com.hemovia.api.requisicoes.model.entity.BloodRequest;
import com.hemovia.api.requisicoes.repository.jpa.BloodRequestRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

// Implementa o contrato de Requisições com a tabela do próprio contexto
@Repository
public class ConsultaDeRequisicoesAdapter implements ConsultaDeRequisicoes {
    private final BloodRequestRepository requests;

    public ConsultaDeRequisicoesAdapter(BloodRequestRepository requests) {
        this.requests = requests;
    }

    @Override
    public Optional<BloodRequest> bloquearRequisicao(UUID id) {
        return requests.lockById(id);
    }
}
