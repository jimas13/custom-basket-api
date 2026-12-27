package com.jimas13.basket.infrastructure.persistence.configuration;

import com.jimas13.basket.application.ports.BasketRepository;
import com.jimas13.basket.application.ports.ProductRepository;
import com.jimas13.basket.application.ports.TransactionManager;
import com.jimas13.basket.infrastructure.persistence.repositories.JpaBasketRepository;
import com.jimas13.basket.infrastructure.persistence.repositories.JpaProductRepository;
import com.jimas13.basket.infrastructure.persistence.transactions.SpringTransactionManager;
import jakarta.persistence.EntityManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
public class InfrastructureConfiguration {

    @Bean
    public ProductRepository productRepository(
            EntityManager entityManager) {

        return new JpaProductRepository(entityManager);
    }

    @Bean
    public BasketRepository basketRepository(
            EntityManager entityManager) {

        return new JpaBasketRepository(entityManager);
    }

    @Bean
    public TransactionManager applicationTransactionManager(
            PlatformTransactionManager platformTransactionManager) {

        return new SpringTransactionManager(
                new TransactionTemplate(platformTransactionManager)
        );
    }}