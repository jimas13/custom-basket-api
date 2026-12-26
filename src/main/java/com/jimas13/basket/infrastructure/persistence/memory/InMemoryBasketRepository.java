package com.jimas13.basket.infrastructure.persistence.memory;

import com.jimas13.basket.application.ports.BasketRepository;
import com.jimas13.basket.domain.basket.Basket;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryBasketRepository implements BasketRepository {

    private final Map<Long, Basket> baskets = new ConcurrentHashMap<>();

    @Override
    public Optional<Basket> findById(Long id) {
        return Optional.ofNullable(baskets.get(id));
    }

    @Override
    public Basket save(Basket basket) {
        baskets.put(basket.getId(), basket);
        return basket;
    }
}