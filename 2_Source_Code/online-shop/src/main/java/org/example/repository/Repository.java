package org.example.repository;

import java.util.List;
import java.util.Optional;

/**
 * Storage abstraction for one kind of entity. Services depend on this abstraction,
 * never on a concrete storage technology (Dependency Inversion Principle).
 *
 * <p>Contract every implementation must honour (so that implementations are substitutable):
 * {@link #save} inserts or replaces the entity with the same id, {@link #findById} never
 * returns {@code null}, and {@link #findAll} returns an unmodifiable snapshot in insertion order.
 *
 * @param <T> entity type
 */
public interface Repository<T> {

    void save(T entity);

    Optional<T> findById(String id);

    List<T> findAll();
}
