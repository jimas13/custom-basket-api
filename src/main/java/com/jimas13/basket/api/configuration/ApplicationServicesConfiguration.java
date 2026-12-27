package com.jimas13.basket.api.configuration;

import com.jimas13.basket.api.mappers.BasketResponseMapper;
import com.jimas13.basket.api.mappers.ProductResponseMapper;
import com.jimas13.basket.application.basket.BasketService;
import com.jimas13.basket.application.ports.BasketRepository;
import com.jimas13.basket.application.ports.ProductRepository;
import com.jimas13.basket.application.ports.TransactionManager;
import com.jimas13.basket.application.product.ProductService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationServicesConfiguration {
    @Bean
    public BasketService basketService(
            BasketRepository basketRepository,
            ProductRepository productRepository,
            TransactionManager transactionManager) {

        return new BasketService(
                basketRepository,
                productRepository,
                transactionManager
        );
    }

    @Bean
    public BasketResponseMapper basketResponseMapper() {
        return new BasketResponseMapper();
    }

    @Bean
    public ProductService productService(
            ProductRepository productRepository,
            TransactionManager transactionManager) {

        return new ProductService(
                productRepository,
                transactionManager
        );
    }
    @Bean

    public ProductResponseMapper productResponseMapper() {
        return new ProductResponseMapper();
    }
}