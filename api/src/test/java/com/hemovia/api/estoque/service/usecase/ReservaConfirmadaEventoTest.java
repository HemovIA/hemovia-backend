package com.hemovia.api.estoque.service.usecase;

import com.hemovia.api.compartilhado.model.enums.BloodComponent;
import com.hemovia.api.compartilhado.model.enums.BloodType;
import com.hemovia.api.compartilhado.model.enums.RhFactor;
import com.hemovia.api.compartilhado.service.port.output.ClockProvider;
import com.hemovia.api.estoque.model.contrato.PedidoDeReserva;
import com.hemovia.api.estoque.model.domain.Alocacao;
import com.hemovia.api.estoque.model.domain.evento.ReservaConfirmada;
import com.hemovia.api.estoque.model.entity.Allocation;
import com.hemovia.api.estoque.model.entity.BloodBag;
import com.hemovia.api.estoque.model.enums.BloodBagStatus;
import com.hemovia.api.estoque.model.exception.InsufficientInventoryException;
import com.hemovia.api.estoque.repository.port.RequestAllocationStore;
import com.hemovia.api.rede.model.entity.BloodCenter;
import com.hemovia.api.requisicoes.model.entity.BloodRequest;
import com.hemovia.api.requisicoes.model.enums.RequestStatus;
import com.hemovia.api.requisicoes.repository.jpa.BloodRequestRepository;
import com.hemovia.api.requisicoes.service.ReservaConfirmadaListener;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/*
Evento de domínio entre contextos: o Estoque publica ReservaConfirmada e Requisições reage a ele.
*/
class ReservaConfirmadaEventoTest {

    private static final Instant AGORA = Instant.parse("2026-12-01T12:00:00Z");
    private static final LocalDate HOJE = LocalDate.of(2026, 12, 1);
    private final UUID hemocentro = UUID.randomUUID();

    private static ClockProvider relogio() {
        var relogio = mock(ClockProvider.class);
        when(relogio.now()).thenReturn(AGORA);
        when(relogio.today()).thenReturn(HOJE);
        return relogio;
    }

    private BloodBag bolsa(int diasParaVencer) {
        var centro = new BloodCenter();
        centro.setId(hemocentro);
        var bag = new BloodBag();
        bag.setId(UUID.randomUUID());
        bag.setBloodCenter(centro);
        bag.setComponent(BloodComponent.RED_BLOOD_CELLS);
        bag.setBloodTypeEnum(BloodType.O);
        bag.setRhFactor(RhFactor.NEGATIVE);
        bag.setExpirationDate(HOJE.plusDays(diasParaVencer));
        bag.setStatus(BloodBagStatus.AVAILABLE);
        return bag;
    }

    @Test
    @DisplayName("@spec:AC-167 Estoque confirma pelo agregado e publica ReservaConfirmada sem mexer na requisição")
    void ac167_estoquePublicaReservaConfirmada() {
        var store = mock(RequestAllocationStore.class);
        ClockProvider relogio = relogio();
        var eventos = mock(ApplicationEventPublisher.class);
        var depois = bolsa(20);
        var antes = bolsa(4);
        when(store.lockEligibleBags(hemocentro, BloodComponent.RED_BLOOD_CELLS, HOJE)).thenReturn(List.of(depois, antes));
        var gravada = new Allocation();
        gravada.setId(UUID.randomUUID());
        when(store.reserve(any(Alocacao.class), any())).thenReturn(gravada);
        var requisicao = UUID.randomUUID();

        var evento = new ConfirmarReservaDeBolsas(store, relogio, eventos).reservar(new PedidoDeReserva(requisicao, hemocentro,
                BloodComponent.RED_BLOOD_CELLS, BloodType.A, RhFactor.POSITIVE, 1));

        var publicado = ArgumentCaptor.forClass(Object.class);
        verify(eventos).publishEvent(publicado.capture());
        assertThat(publicado.getValue()).isEqualTo(evento);
        assertThat(evento.alocacaoId()).isEqualTo(gravada.getId());
        assertThat(evento.requisicaoId()).isEqualTo(requisicao);
        assertThat(evento.bolsasReservadas()).containsExactly(antes.getId());
    }

    @Test
    @DisplayName("@spec:AC-167 sem estoque suficiente nada é gravado nem publicado")
    void ac167_semEstoqueNaoPublica() {
        var store = mock(RequestAllocationStore.class);
        var eventos = mock(ApplicationEventPublisher.class);
        when(store.lockEligibleBags(any(), any(), any())).thenReturn(List.of(bolsa(5)));

        assertThatThrownBy(() -> new ConfirmarReservaDeBolsas(store, relogio(), eventos).reservar(new PedidoDeReserva(
                UUID.randomUUID(), hemocentro, BloodComponent.RED_BLOOD_CELLS, BloodType.O, RhFactor.NEGATIVE, 2)))
                .isInstanceOf(InsufficientInventoryException.class);
        verify(store, never()).reserve(any(), any());
        verify(eventos, never()).publishEvent(any(Object.class));
    }

    @Test
    @DisplayName("@spec:AC-167 Requisições consome ReservaConfirmada e marca a requisição como ALLOCATED")
    void ac167_requisicoesConsomeEvento() {
        var requests = mock(BloodRequestRepository.class);
        var requisicao = new BloodRequest();
        requisicao.setStatus(RequestStatus.PENDING);
        var id = UUID.randomUUID();
        when(requests.findById(id)).thenReturn(Optional.of(requisicao));

        new ReservaConfirmadaListener(requests).quandoReservaConfirmada(
                new ReservaConfirmada(UUID.randomUUID(), id, hemocentro, List.of(UUID.randomUUID())));

        assertThat(requisicao.getStatus()).isEqualTo(RequestStatus.ALLOCATED);
    }
}
