package com.hemovia.api.estoque.model.domain;

import com.hemovia.api.compartilhado.model.enums.BloodComponent;
import com.hemovia.api.compartilhado.model.enums.BloodType;
import com.hemovia.api.compartilhado.model.enums.RhFactor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/*
Testes do agregado Alocação em Java puro: sem banco, sem Spring.
*/
class AlocacaoTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 1);
    private static final UUID HEMOCENTRO = UUID.randomUUID();
    private static final TipoSanguineo A_POSITIVO = new TipoSanguineo(BloodType.A, RhFactor.POSITIVE);
    private static final TipoSanguineo AB_NEGATIVO = new TipoSanguineo(BloodType.AB, RhFactor.NEGATIVE);

    private static Alocacao alocacaoPendente(int quantidade, TipoSanguineo receptor) {
        return Alocacao.nova(UUID.randomUUID(), UUID.randomUUID(), HEMOCENTRO, new QuantidadeSolicitada(quantidade),
                new CriteriosDeSelecao(BloodComponent.RED_BLOOD_CELLS, receptor, HOJE));
    }

    private static BolsaCandidata bolsa(TipoSanguineo tipo, int diasParaVencer) {
        return new BolsaCandidata(UUID.randomUUID(), HEMOCENTRO, BloodComponent.RED_BLOOD_CELLS, tipo,
                new Validade(HOJE.plusDays(diasParaVencer)), true);
    }

    @Test
    @DisplayName("@spec:AC-158 estoque suficiente confirma exatamente a quantidade solicitada, das bolsas que vencem primeiro")
    void ac158_confirmaPorFefo() {
        var alocacao = alocacaoPendente(2, A_POSITIVO);
        var venceDepois = bolsa(A_POSITIVO, 30);
        var venceAntes = bolsa(TipoSanguineo.of(BloodType.O, RhFactor.NEGATIVE), 3);
        var venceNoMeio = bolsa(A_POSITIVO, 10);

        alocacao.confirmar(List.of(venceDepois, venceAntes, venceNoMeio));

        assertThat(alocacao.confirmada()).isTrue();
        assertThat(alocacao.itensDeReserva()).hasSize(2);
        assertThat(alocacao.bolsasReservadas()).containsExactly(venceAntes.id(), venceNoMeio.id());
    }

    @Test
    @DisplayName("@spec:AC-159 estoque elegível insuficiente rejeita a alocação sem reserva parcial")
    void ac159_estoqueInsuficiente() {
        var alocacao = alocacaoPendente(5, AB_NEGATIVO);
        var elegiveis = List.of(bolsa(AB_NEGATIVO, 5), bolsa(AB_NEGATIVO, 8));

        assertThatThrownBy(() -> alocacao.confirmar(elegiveis)).isInstanceOf(EstoqueInsuficienteException.class);

        assertThat(alocacao.confirmada()).isFalse();
        assertThat(alocacao.itensDeReserva()).isEmpty();
    }

    @Test
    @DisplayName("@spec:AC-160 bolsa vencida, incompatível, indisponível ou de outro hemocentro não entra na alocação")
    void ac160_ignoraBolsasInelegiveis() {
        var alocacao = alocacaoPendente(1, AB_NEGATIVO);
        var vencida = bolsa(AB_NEGATIVO, 0);
        var incompativel = bolsa(A_POSITIVO, 5);
        var indisponivel = new BolsaCandidata(UUID.randomUUID(), HEMOCENTRO, BloodComponent.RED_BLOOD_CELLS,
                AB_NEGATIVO, new Validade(HOJE.plusDays(5)), false);
        var outroHemocentro = new BolsaCandidata(UUID.randomUUID(), UUID.randomUUID(), BloodComponent.RED_BLOOD_CELLS,
                AB_NEGATIVO, new Validade(HOJE.plusDays(5)), true);
        var outroComponente = new BolsaCandidata(UUID.randomUUID(), HEMOCENTRO, BloodComponent.PLASMA,
                AB_NEGATIVO, new Validade(HOJE.plusDays(5)), true);

        assertThatThrownBy(() -> alocacao.confirmar(
                List.of(vencida, incompativel, indisponivel, outroHemocentro, outroComponente)))
                .isInstanceOf(EstoqueInsuficienteException.class);
        assertThat(alocacao.itensDeReserva()).isEmpty();

        var elegivel = bolsa(AB_NEGATIVO, 2);
        alocacao.confirmar(List.of(vencida, incompativel, elegivel));
        assertThat(alocacao.bolsasReservadas()).containsExactly(elegivel.id());
    }

    @Test
    @DisplayName("@spec:AC-160 bolsa repetida na lista é rejeitada como operação inválida")
    void ac160_rejeitaBolsaRepetida() {
        var alocacao = alocacaoPendente(2, A_POSITIVO);
        var repetida = bolsa(A_POSITIVO, 5);

        assertThatThrownBy(() -> alocacao.confirmar(List.of(repetida, repetida, bolsa(A_POSITIVO, 9))))
                .isInstanceOf(AlocacaoInvalidaException.class);
        assertThat(alocacao.confirmada()).isFalse();
    }

    @Test
    @DisplayName("@spec:AC-161 alocação confirmada não aceita nova confirmação")
    void ac161_naoReconfirma() {
        var alocacao = alocacaoPendente(1, A_POSITIVO);
        alocacao.confirmar(List.of(bolsa(A_POSITIVO, 4)));

        assertThatThrownBy(() -> alocacao.confirmar(List.of(bolsa(A_POSITIVO, 6))))
                .isInstanceOf(AlocacaoInvalidaException.class);
        assertThat(alocacao.itensDeReserva()).hasSize(1);
    }

    @Test
    @DisplayName("@spec:AC-161 os itens de reserva só mudam pela raiz")
    void ac161_itensSomenteLeitura() {
        var alocacao = alocacaoPendente(1, A_POSITIVO);
        var candidatas = new ArrayList<>(List.of(bolsa(A_POSITIVO, 4)));
        alocacao.confirmar(candidatas);
        candidatas.clear();

        assertThat(alocacao.itensDeReserva()).hasSize(1);
        assertThatThrownBy(() -> alocacao.itensDeReserva().clear()).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> alocacao.bolsasReservadas().add(UUID.randomUUID()))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
