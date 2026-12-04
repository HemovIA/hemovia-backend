package com.hemovia.api.expedicao.service.usecase;

import com.hemovia.api.expedicao.dto.internal.TripPlan.Candidate;
import com.hemovia.api.expedicao.model.algorithm.graph.NearestNeighborRouteOrder;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

final class StopSequenceOptimizer {
    private final List<List<Candidate>> stops;
    private final long[][] times;
    private final Instant departure;
    private final long serviceSeconds;
    private final boolean returnToCenter;
    private Result best;

    record Result(List<Integer> order, int late, long lateness, long[] priorities, long duration) { }

    StopSequenceOptimizer(List<List<Candidate>> stops, long[][] times, Instant departure,
                          long serviceSeconds, boolean returnToCenter) {
        this.stops = stops;
        this.times = times;
        this.departure = departure;
        this.serviceSeconds = serviceSeconds;
        this.returnToCenter = returnToCenter;
    }

    Result solve() {
        seedWithNearestNeighbor();
        search(new ArrayList<>(), 0, 0, 0, 0, 0, new long[4]);
        return best;
    }

    private void seedWithNearestNeighbor() {
        List<Integer> order = NearestNeighborRouteOrder.find(times, returnToCenter);
        if (order.size() != stops.size()) return;
        long elapsed = 0;
        long lateness = 0;
        int late = 0;
        int from = 0;
        long[] priorities = new long[4];
        for (int next : order) {
            elapsed += times[from][next] + serviceSeconds;
            Instant delivery = departure.plusSeconds(elapsed);
            for (Candidate item : stops.get(next - 1)) {
                priorities[3 - item.priority().ordinal()] += elapsed;
                if (item.deadline() != null && delivery.isAfter(item.deadline())) {
                    late++;
                    lateness += java.time.Duration.between(item.deadline(), delivery).toMillis();
                }
            }
            from = next;
        }
        long back = returnToCenter ? times[from][0] : 0;
        if (back >= 0) best = new Result(order, late, lateness, priorities, elapsed + back);
    }

    private void search(List<Integer> order, int visited, int origin, long elapsed,
                        int late, long lateness, long[] priorities) {
        if (best != null && (late > best.late || late == best.late && lateness > best.lateness)) {
            return;
        }
        if (order.size() == stops.size()) {
            long back = returnToCenter ? times[origin][0] : 0;
            if (back >= 0) {
                var candidate = new Result(List.copyOf(order), late, lateness, priorities.clone(), elapsed + back);
                if (best == null || RANK.compare(candidate, best) < 0) {
                    best = candidate;
                }
            }
            return;
        }
        for (int next = 1; next <= stops.size(); next++) {
            int flag = 1 << (next - 1);
            long travel = times[origin][next];
            if ((visited & flag) != 0 || travel < 0) {
                continue;
            }
            long delivery = elapsed + travel + serviceSeconds;
            var deliveryAt = departure.plusSeconds(delivery);
            int nextLate = late;
            long nextLateness = lateness;
            for (var item : stops.get(next - 1)) {
                priorities[3 - item.priority().ordinal()] += delivery;
                if (item.deadline() != null && deliveryAt.isAfter(item.deadline())) {
                    nextLate++;
                    nextLateness += java.time.Duration.between(item.deadline(), deliveryAt).toMillis();
                }
            }
            order.add(next);
            search(order, visited | flag, next, delivery, nextLate, nextLateness, priorities);
            order.removeLast();
            for (var item : stops.get(next - 1)) {
                priorities[3 - item.priority().ordinal()] -= delivery;
            }
        }
    }

    private static final Comparator<Result> RANK = Comparator.comparingInt(Result::late)
            .thenComparingLong(Result::lateness)
            .thenComparing(Result::priorities, Arrays::compare)
            .thenComparingLong(Result::duration);
}
