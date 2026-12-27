package com.jimas13.basket.application.product;

import com.jimas13.basket.application.exceptions.ProductNotFoundException;
import com.jimas13.basket.application.ports.ProductRepository;
import com.jimas13.basket.application.ports.TransactionManager;

import com.jimas13.basket.domain.product.Product;

import java.math.BigDecimal;
import java.util.List;


public class ProductService {
    private final ProductRepository productRepository;
    private final TransactionManager transactionManager;

    public ProductService(
            ProductRepository productRepository,
            TransactionManager transactionManager) {

        this.productRepository = productRepository;
        this.transactionManager = transactionManager;
    }

    public Product createProduct(
            String name,
            String description,
            BigDecimal price) {

        return transactionManager.execute(() -> {

            Product product = new Product(
                    null,
                    name,
                    description,
                    price
            );

            return productRepository.save(product);
        });
    }

    public Product getProduct(Long productId) {

        return transactionManager.execute(() ->
                productRepository.findById(productId)
                        .orElseThrow(() ->
                                new ProductNotFoundException(productId))
        );
    }

    public List<Product> getProducts() {

        return transactionManager.execute(
                () -> productRepository.findAll()
        );
    }
}