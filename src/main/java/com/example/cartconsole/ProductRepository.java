package com.example.cartconsole;

import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class ProductRepository {

    private final Map<Long, Product> storage = new ConcurrentHashMap<>();

    public ProductRepository() {
        // ініціалізуємо дані при старті
        save(new Product(1L, "Хліб пшеничний 500 г", new BigDecimal("25.00")));
        save(new Product(2L, "Молоко 2,5% 1 л", new BigDecimal("32.50")));
        save(new Product(3L, "Сир твердий 200 г", new BigDecimal("95.00")));
        save(new Product(4L, "Яблука 1 кг", new BigDecimal("45.00")));
        save(new Product(5L, "Яйця курячі 10 шт", new BigDecimal("52.00")));
    }

    // CRUD
    public List<Product> findAll() { return new ArrayList<>(storage.values()); }

    public Optional<Product> findById(Long id) { return Optional.ofNullable(storage.get(id)); }

    public Product save(Product p) {
        if (p.getId() == null) {
            long nextId = storage.keySet().stream().mapToLong(Long::longValue).max().orElse(0L) + 1;
            p.setId(nextId);
        }
        storage.put(p.getId(), p);
        return p;
    }

    public Optional<Product> update(Long id, Product updated) {
        if (!storage.containsKey(id)) return Optional.empty();
        updated.setId(id);
        storage.put(id, updated);
        return Optional.of(updated);
    }

    public boolean deleteById(Long id) { return storage.remove(id) != null; }
}