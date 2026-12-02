package org.example.repository;

import java.util.List;
import java.util.Optional;

/**
 * Where the objects of one type are kept. Services only know this interface,
 * so the way data is stored can change without changing them (DIP).
 */
public interface Repository<T> {

    /**
     * MODIFIES: this
     * EFFECTS: stores item. An item with the same id is replaced and keeps its place.
     */
    void save(T item);

    /** EFFECTS: returns the item with this id, or an empty Optional if there is none. */
    Optional<T> findById(String id);

    /** EFFECTS: returns all items in the order they were first saved. */
    List<T> findAll();
}
