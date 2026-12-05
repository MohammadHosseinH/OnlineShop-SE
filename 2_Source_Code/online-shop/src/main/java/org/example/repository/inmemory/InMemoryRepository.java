package org.example.repository.inmemory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import org.example.repository.Repository;

/**
 * Reusable {@link Repository} implementation that keeps entities in a map (insertion order).
 *
 * @param <T> entity type
 */
public abstract class InMemoryRepository<T> implements Repository<T> {

    private final Map<String, T> store = new LinkedHashMap<>();
    private final Function<T, String> idExtractor;

    protected InMemoryRepository(Function<T, String> idExtractor) {
        this.idExtractor = idExtractor;
    }

    @Override
    public void save(T entity) {
        store.put(idExtractor.apply(entity), entity);
    }

    @Override
    public Optional<T> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(store.values());
    }
}
