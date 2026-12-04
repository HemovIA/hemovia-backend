package com.hemovia.api.expedicao.model.algorithm.graph;

import java.util.ArrayList;
import java.util.List;

/**
 * Busca gulosa de vizinho mais próximo sobre uma matriz de tempos.
 * Índice 0 é a origem; os índices 1..n são paradas. Valores negativos indicam
 * trechos indisponíveis. A ordem retornada serve como rota inicial do otimizador.
 */
public final class NearestNeighborRouteOrder {
    private NearestNeighborRouteOrder() { }

    public static List<Integer> find(long[][] times, boolean returnToOrigin) {
        if (times == null || times.length == 0) throw new IllegalArgumentException("Matriz de tempos vazia.");
        int size = times.length;
        for (long[] row : times) {
            if (row == null || row.length != size) throw new IllegalArgumentException("Matriz de tempos deve ser quadrada.");
        }
        boolean[] visited = new boolean[size];
        visited[0] = true;
        List<Integer> route = new ArrayList<>(size - 1);
        int current = 0;
        while (route.size() < size - 1) {
            int nearest = -1;
            long nearestTime = Long.MAX_VALUE;
            for (int candidate = 1; candidate < size; candidate++) {
                long time = times[current][candidate];
                if (!visited[candidate] && time >= 0 && time < nearestTime) {
                    nearest = candidate;
                    nearestTime = time;
                }
            }
            if (nearest < 0) return List.of();
            visited[nearest] = true;
            route.add(nearest);
            current = nearest;
        }
        if (returnToOrigin && size > 1 && times[current][0] < 0) return List.of();
        return List.copyOf(route);
    }
}
