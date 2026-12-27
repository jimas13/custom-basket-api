package com.jimas13.basket.infrastructure.persistence.memory;

import com.jimas13.basket.application.ports.ProductRepository;
import com.jimas13.basket.domain.product.Product;
import jdk.jshell.spi.ExecutionControl;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryProductRepository implements ProductRepository {

    private final Map<Long, Product> products = new ConcurrentHashMap<>();

    @Override
    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(products.get(id));
    }

    @Override
    public List<Product> findAll() {
        return List.of();
    }

    @Override
    public Product save(Product product) {
        products.put(product.getId(), product);
        return product;
    }
}