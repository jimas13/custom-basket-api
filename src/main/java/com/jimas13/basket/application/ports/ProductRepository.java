package com.jimas13.basket.application.ports;

import com.jimas13.basket.domain.product.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {

    Optional<Product> findById(Long id);

    List<Product> findAll();

    Product save(Product product);
}