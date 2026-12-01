package com.hemovia.api.estoque.service.usecase;

import com.hemovia.api.compartilhado.service.port.output.ClockProvider;
import com.hemovia.api.estoque.model.contrato.PedidoDeReserva;
import com.hemovia.api.estoque.model.contrato.ReservaDeBolsas;
import com.hemovia.api.estoque.model.domain.Alocacao;
import com.hemovia.api.estoque.model.domain.BolsaCandidata;
import com.hemovia.api.estoque.model.domain.CriteriosDeSelecao;
import com.hemovia.api.estoque.model.domain.EstoqueInsuficienteException;
import com.hemovia.api.estoque.model.domain.QuantidadeSolicitada;
import com.hemovia.api.estoque.model.domain.TipoSanguineo;
import com.hemovia.api.estoque.model.domain.Validade;
import com.hemovia.api.estoque.model.domain.evento.ReservaConfirmada;
import com.hemovia.api.estoque.model.entity.BloodBag;
import com.hemovia.api.estoque.model.enums.BloodBagStatus;
import com.hemovia.api.estoque.model.exception.InsufficientInventoryException;
import com.hemovia.api.estoque.repository.port.RequestAllocationStore;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneOffset;
import java.util.UUID;

/*
Caso de uso do Estoque que implementa o contrato ReservaDeBolsas. Monta o agregado Alocacao, entrega a ele as
bolsas travadas no banco, grava o resultado e publica ReservaConfirmada para os outros contextos.
*/
@Service
public class ConfirmarReservaDeBolsas implements ReservaDeBolsas {
    private final RequestAllocationStore store;
    private final ClockProvider clock;
    private final ApplicationEventPublisher eventos;

    public ConfirmarReservaDeBolsas(RequestAllocationStore store, ClockProvider clock, ApplicationEventPublisher eventos) {
        this.store = store;
        this.clock = clock;
        this.eventos = eventos;
    }

    // Participa da transação de quem pediu a reserva: tudo é gravado junto ou nada é gravado (ADR 0002)
    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public ReservaConfirmada reservar(PedidoDeReserva pedido) {
        var hoje = clock.now().atZone(ZoneOffset.UTC).toLocalDate();
        var criterios = new CriteriosDeSelecao(pedido.hemocomponente(),
                TipoSanguineo.of(pedido.grupoAbo(), pedido.fatorRh()), hoje);
        var alocacao = Alocacao.nova(UUID.randomUUID(), pedido.requisicaoId(), pedido.hemocentroId(),
                new QuantidadeSolicitada(pedido.quantidade()), criterios);
        var travadas = store.lockEligibleBags(pedido.hemocentroId(), pedido.hemocomponente(), hoje);
        try {
            alocacao.confirmar(travadas.stream().map(ConfirmarReservaDeBolsas::candidata).toList());
        } catch (EstoqueInsuficienteException faltaDeEstoque) {
            throw new InsufficientInventoryException();
        }
        var gravada = store.reserve(alocacao, travadas);
        var evento = new ReservaConfirmada(gravada.getId(), pedido.requisicaoId(), pedido.hemocentroId(),
                alocacao.bolsasReservadas());
        eventos.publishEvent(evento);
        return evento;
    }

    // Traduz a entidade JPA para o valor que o agregado entende
    private static BolsaCandidata candidata(BloodBag bolsa) {
        return new BolsaCandidata(bolsa.getId(), bolsa.getBloodCenter().getId(), bolsa.getComponent(),
                TipoSanguineo.of(bolsa.getBloodTypeEnum(), bolsa.getRhFactor()),
                new Validade(bolsa.getExpirationDate()), bolsa.getStatus() == BloodBagStatus.AVAILABLE);
    }
}
