package dev.atis.library.repository;

import dev.atis.library.exception.NotFoundException;
import dev.atis.library.model.Identifiable;

import java.util.List;
import java.util.Optional;

public interface Repository<T extends Identifiable<K>, K> {

    void add(T item);

    Optional<T> findByKey(K key);

    boolean remove(K key);

    List<T> findAll();

    int count();

    default T requireByKey(K key){
        Optional<T> item = findByKey(key);
        if(item.isEmpty()) {
            throw new NotFoundException("No item with key " + key);
        }
        return item.get();
    }
}
