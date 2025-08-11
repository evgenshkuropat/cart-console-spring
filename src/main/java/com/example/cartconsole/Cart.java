package com.example.cartconsole;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE) // кожен запит — новий кошик
public class Cart {

    // Зберігаємо як productId -> qty
    private final Map<Long, Integer> items = new LinkedHashMap<>();

    public void add(Long productId) {
        items.merge(productId, 1, Integer::sum);
    }

    public void removeOne(Long productId) {
        items.computeIfPresent(productId, (id, qty) -> (qty > 1) ? qty - 1 : null);
    }

    public void removeAllOf(Long productId) {
        items.remove(productId);
    }

    public Map<Long, Integer> getItems() { return items; }

    public boolean isEmpty() { return items.isEmpty(); }

    public BigDecimal total(ProductRepository repo) {
        BigDecimal sum = BigDecimal.ZERO;
        for (var e : items.entrySet()) {
            var p = repo.findById(e.getKey()).orElse(null);
            if (p != null) {
                sum = sum.add(p.getPrice().multiply(BigDecimal.valueOf(e.getValue())));
            }
        }
        return sum;
    }
}