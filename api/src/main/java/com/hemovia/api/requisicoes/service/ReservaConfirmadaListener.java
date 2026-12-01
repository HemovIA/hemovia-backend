package com.hemovia.api.requisicoes.service;

import com.hemovia.api.compartilhado.model.exception.ResourceNotFoundException;
import com.hemovia.api.estoque.model.domain.evento.ReservaConfirmada;
import com.hemovia.api.requisicoes.model.enums.RequestStatus;
import com.hemovia.api.requisicoes.repository.jpa.BloodRequestRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/*
Requisições consome o evento ReservaConfirmada publicado pelo Estoque. O ouvinte é síncrono e roda na mesma
transação: se a mudança de estado falhar, a reserva também é desfeita (ADR 0002).
*/
@Component
public class ReservaConfirmadaListener {
    private final BloodRequestRepository requests;

    public ReservaConfirmadaListener(BloodRequestRepository requests) {
        this.requests = requests;
    }

    @EventListener
    public void quandoReservaConfirmada(ReservaConfirmada evento) {
        var request = requests.findById(evento.requisicaoId())
                .orElseThrow(() -> new ResourceNotFoundException("Requisição", evento.requisicaoId()));
        request.setStatus(RequestStatus.ALLOCATED);
    }
}
