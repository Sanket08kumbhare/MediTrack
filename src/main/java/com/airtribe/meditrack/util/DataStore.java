package com.airtribe.meditrack.util;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;


public class DataStore<T> {

    private final Map<String, T> store = new HashMap<>();
    private final java.util.function.Function<T, String> idExtractor;

    
    public DataStore(java.util.function.Function<T, String> idExtractor) {
        this.idExtractor = idExtractor;
    }

    
    public void save(T entity) {
        store.put(idExtractor.apply(entity), entity);
    }

    
    public Optional<T> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

   
    public List<T> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(store.values()));
    }

  
    public boolean deleteById(String id) {
        return store.remove(id) != null;
    }

    
    public int count() {
        return store.size();
    }

    
    public List<T> findWhere(Predicate<T> predicate) {
        return store.values().stream()
                .filter(predicate)
                .collect(Collectors.toList());
    }

    
    public List<T> findAllSorted(Comparator<T> comparator) {
        return store.values().stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    
    public boolean exists(String id) {
        return store.containsKey(id);
    }

   
    public void clear() {
        store.clear();
    }
}
