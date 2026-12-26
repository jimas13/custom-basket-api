package com.jimas13.basket.application.ports;

import com.jimas13.basket.domain.basket.Basket;

import java.util.Optional;

public interface BasketRepository {

    Optional<Basket> findById(Long id);

    Basket save(Basket basket);
}