package com.jimas13.basket.api.configuration;

import com.jimas13.basket.application.ports.BasketRepository;
import com.jimas13.basket.application.ports.ProductRepository;

import com.jimas13.basket.infrastructure.persistence.memory.InMemoryBasketRepository;
import com.jimas13.basket.infrastructure.persistence.memory.InMemoryProductRepository;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InfrastructureConfiguration {

    @Bean
    public BasketRepository basketRepository() {
        return new InMemoryBasketRepository();
    }

    @Bean
    public ProductRepository productRepository() {
        return new InMemoryProductRepository();
    }
}