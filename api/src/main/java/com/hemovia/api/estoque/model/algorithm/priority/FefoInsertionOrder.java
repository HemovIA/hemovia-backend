package com.hemovia.api.estoque.model.algorithm.priority;

import com.hemovia.api.estoque.model.domain.BolsaCandidata;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Ordena por validade com inserção ordenada, como especificado para a AED U2. */
public final class FefoInsertionOrder {
    private FefoInsertionOrder() { }

    public static List<BolsaCandidata> sort(List<BolsaCandidata> bags) {
        Objects.requireNonNull(bags, "bags");
        List<BolsaCandidata> ordered = new ArrayList<>(bags.size());
        for (BolsaCandidata bag : bags) {
            Objects.requireNonNull(bag, "bag");
            int position = ordered.size();
            while (position > 0 && ordered.get(position - 1).validade().compareTo(bag.validade()) > 0) {
                position--;
            }
            ordered.add(position, bag);
        }
        return List.copyOf(ordered);
    }
}
