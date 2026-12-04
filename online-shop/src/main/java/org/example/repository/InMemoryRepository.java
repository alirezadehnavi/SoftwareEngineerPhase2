package org.example.repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/** Keeps the items in memory. Everything is lost when the program closes. */
public class InMemoryRepository<T> implements Repository<T> {

    // LinkedHashMap keeps the order of the first save
    private final Map<String, T> items = new LinkedHashMap<>();
    private final Function<T, String> idOf;

    // idOf gives the id of an item, for example Product::getId
    public InMemoryRepository(Function<T, String> idOf) {
        this.idOf = idOf;
    }

    @Override
    public void save(T item) {
        items.put(idOf.apply(item), item);
    }

    @Override
    public Optional<T> findById(String id) {
        return Optional.ofNullable(items.get(id));
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(items.values());
    }
}
