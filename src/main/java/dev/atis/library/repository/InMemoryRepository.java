package dev.atis.library.repository;

import dev.atis.library.model.Identifiable;

import java.util.*;

public class InMemoryRepository<T extends Identifiable<K>, K> implements Repository<T, K> {

    private final Map<K, T> items = new LinkedHashMap<>();

    public InMemoryRepository() {
    }


    @Override
    public void add(T item) {
        Objects.requireNonNull(item, "item is null");
        if (items.containsKey(item.key())) {
            throw new IllegalArgumentException("item already exists");
        }
        items.put(item.key(), item);
    }

    @Override
    public Optional<T> findByKey(K key) {
        Objects.requireNonNull(key, "key is null");
        return Optional.ofNullable(items.get(key));
    }

    @Override
    public boolean remove(K key) {
        Objects.requireNonNull(key, "key is null");
        return items.remove(key) != null;
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(items.values());
    }

    @Override
    public int count() {
        return items.size();
    }
}
