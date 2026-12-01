package com.hemovia.api.estoque.model.domain;

import com.hemovia.api.compartilhado.model.enums.BloodComponent;
import com.hemovia.api.compartilhado.model.enums.BloodType;
import com.hemovia.api.compartilhado.model.enums.RhFactor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/*
Objetos de valor do contexto Estoque: validação no construtor, imutabilidade e igualdade por valor.
*/
class ObjetosDeValorTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 1);

    @Test
    @DisplayName("@spec:AC-162 quantidade solicitada precisa ser positiva")
    void ac162_quantidadeSolicitada() {
        assertThatThrownBy(() -> new QuantidadeSolicitada(0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new QuantidadeSolicitada(-3)).isInstanceOf(IllegalArgumentException.class);
        assertThat(new QuantidadeSolicitada(4)).isEqualTo(new QuantidadeSolicitada(4));
        assertThat(new QuantidadeSolicitada(4).valor()).isEqualTo(4);
    }

    @Test
    @DisplayName("@spec:AC-162 tipo sanguíneo exige grupo ABO e fator Rh e responde a compatibilidade")
    void ac162_tipoSanguineo() {
        assertThatThrownBy(() -> new TipoSanguineo(null, RhFactor.POSITIVE)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new TipoSanguineo(BloodType.O, null)).isInstanceOf(IllegalArgumentException.class);

        var oNegativo = TipoSanguineo.of(BloodType.O, RhFactor.NEGATIVE);
        var abPositivo = TipoSanguineo.of(BloodType.AB, RhFactor.POSITIVE);
        assertThat(oNegativo.podeDoarPara(abPositivo)).isTrue();
        assertThat(abPositivo.podeDoarPara(oNegativo)).isFalse();
        assertThat(TipoSanguineo.of(BloodType.A, RhFactor.POSITIVE).podeDoarPara(TipoSanguineo.of(BloodType.A, RhFactor.NEGATIVE))).isFalse();
        assertThat(oNegativo).isEqualTo(new TipoSanguineo(BloodType.O, RhFactor.NEGATIVE));
        assertThat(oNegativo.toString()).isEqualTo("O-");
    }

    @Test
    @DisplayName("@spec:AC-162 validade exige data e diz se a bolsa está vencida na data de referência")
    void ac162_validade() {
        assertThatThrownBy(() -> new Validade(null)).isInstanceOf(IllegalArgumentException.class);

        assertThat(new Validade(HOJE).vencidaEm(HOJE)).isTrue();
        assertThat(new Validade(HOJE.minusDays(1)).vencidaEm(HOJE)).isTrue();
        assertThat(new Validade(HOJE.plusDays(1)).vencidaEm(HOJE)).isFalse();
        assertThat(new Validade(HOJE.plusDays(1)).compareTo(new Validade(HOJE.plusDays(2)))).isNegative();
    }

    @Test
    @DisplayName("@spec:AC-162 critérios de seleção exigem hemocomponente, tipo do receptor e data de referência")
    void ac162_criteriosDeSelecao() {
        var tipo = TipoSanguineo.of(BloodType.B, RhFactor.POSITIVE);
        assertThatThrownBy(() -> new CriteriosDeSelecao(null, tipo, HOJE)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new CriteriosDeSelecao(BloodComponent.RED_BLOOD_CELLS, null, HOJE))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new CriteriosDeSelecao(BloodComponent.RED_BLOOD_CELLS, tipo, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(new CriteriosDeSelecao(BloodComponent.RED_BLOOD_CELLS, tipo, HOJE))
                .isEqualTo(new CriteriosDeSelecao(BloodComponent.RED_BLOOD_CELLS, tipo, HOJE));
    }
}
