package com.hemovia.api.estoque.model.algorithm.priority;

import com.hemovia.api.estoque.model.entity.BloodBag;

import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Queue;

// Prepares a FEFO queue from bags already filtered for compatibility.
public final class FefoQueue {
    private FefoQueue() { }

    // Returns a new queue containing only bags expiring after the reference date.
    public static Queue<BloodBag> prepare(Collection<BloodBag> compatibleBags, LocalDate referenceDate) {
        Objects.requireNonNull(compatibleBags, "compatibleBags");
        Objects.requireNonNull(referenceDate, "referenceDate");
        List<BloodBag> ordered = new ArrayList<>();
        for (BloodBag bag : compatibleBags) {
            if (bag.getExpirationDate().isAfter(referenceDate)) {
                int position = ordered.size();
                while (position > 0 && ordered.get(position - 1).getExpirationDate()
                        .isAfter(bag.getExpirationDate())) {
                    position--;
                }
                ordered.add(position, bag);
            }
        }
        return new ArrayDeque<>(ordered);
    }
}
