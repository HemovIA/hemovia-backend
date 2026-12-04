package com.hemovia.api.expedicao.service.usecase;


import com.hemovia.api.expedicao.dto.internal.TripPlan.Candidate;
import com.hemovia.api.requisicoes.model.enums.RequestPriority;
import com.hemovia.api.expedicao.model.exception.InvalidRouteException;
import com.hemovia.api.expedicao.model.algorithm.graph.NearestNeighborRouteOrder;
import com.hemovia.api.expedicao.service.usecase.CalculateDeliveryRoute;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StopSequenceOptimizerTest {
    @Test
    @DisplayName("vizinho mais próximo escolhe a parada alcançável de menor tempo em cada passo")
    void nearestNeighborChoosesClosestNextStop() {
        long[][] times = {
                {0, 7, 2, 9},
                {4, 0, 8, 3},
                {5, 6, 0, 1},
                {2, 3, 4, 0}
        };

        assertThat(NearestNeighborRouteOrder.find(times, false)).containsExactly(2, 3, 1);
    }

    @Test
    @DisplayName("vizinho mais próximo retorna vazio quando uma parada não pode ser alcançada")
    void nearestNeighborReportsDisconnectedStops() {
        long[][] times = {{0, 2, -1}, {-1, 0, -1}, {-1, -1, 0}};

        assertThat(NearestNeighborRouteOrder.find(times, false)).isEmpty();
    }

    @Test
    @DisplayName("@spec:AC-141 erro aponta o estabelecimento com localização incompleta")
    void identifiesInvalidLocation() {
        assertThatThrownBy(() -> CalculateDeliveryRoute.location(null, 0.0, "hospital Recife"))
                .isInstanceOf(InvalidRouteException.class)
                .hasMessageContaining("hospital Recife").hasMessageContaining("cadastro");
    }

    @Test
    @DisplayName("@spec:AC-147 duração total desempata sequências viáveis com a mesma prioridade")
    void minimizesDurationOnPriorityTie() {
        var departure = Instant.parse("2030-01-01T08:00:00Z");
        long[][] durations = {{0, 60, 60}, {20, 0, 80}, {200, 80, 0}};
        var stops = List.of(List.of(cargo("A")), List.of(cargo("B")));
        var route = new StopSequenceOptimizer(stops, durations, departure, 60, true).solve();
        assertThat(route.order()).containsExactly(2, 1);
        assertThat(route.duration()).isEqualTo(280);
    }

    private static Candidate cargo(String name) {
        return new Candidate(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), name, "Recife",
                null, 0, 0, RequestPriority.MEDIUM, null, List.of(UUID.randomUUID()));
    }
}
