package com.jimas13.basket.api.configuration;

import com.jimas13.basket.application.basket.BasketService;
import com.jimas13.basket.application.ports.BasketRepository;
import com.jimas13.basket.application.ports.ProductRepository;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationServicesConfiguration {

    @Bean
    public BasketService basketService(
            BasketRepository basketRepository,
            ProductRepository productRepository) {

        return new BasketService(
                basketRepository,
                productRepository
        );
    }
}