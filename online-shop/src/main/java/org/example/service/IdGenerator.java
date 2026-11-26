package org.example.service;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/** Readable ids like P1, P2, O1 (one counter per prefix). */
public class IdGenerator {

    private final Map<String, Integer> counters = new HashMap<>();

    public String nextId(String prefix) {
        int next = counters.getOrDefault(prefix, 0) + 1;
        counters.put(prefix, next);
        return prefix + next;
    }

    // like nextId, but the id is used only if building the object works (no gaps)
    public <T> T create(String prefix, Function<String, T> builder) {
        int next = counters.getOrDefault(prefix, 0) + 1;
        T result = builder.apply(prefix + next);
        counters.put(prefix, next);
        return result;
    }
}
