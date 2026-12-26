package com.jimas13.basket;

import com.jimas13.basket.application.basket.BasketService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class BasketDependencyInjectionTest {

    @Autowired
    private BasketService basketService;

    @Test
    void shouldRegisterBasketService() {
        assertNotNull(basketService);
    }
}