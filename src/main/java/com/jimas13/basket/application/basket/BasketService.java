package com.jimas13.basket.application.basket;

import com.jimas13.basket.application.ports.BasketRepository;
import com.jimas13.basket.application.ports.ProductRepository;
import com.jimas13.basket.domain.basket.Basket;
import com.jimas13.basket.domain.product.Product;

public class BasketService {

    private final BasketRepository basketRepository;
    private final ProductRepository productRepository;

    public BasketService(
            BasketRepository basketRepository,
            ProductRepository productRepository) {

        this.basketRepository = basketRepository;
        this.productRepository = productRepository;
    }

    public Basket addProduct(Long basketId, Long productId, int quantity) {

        Basket basket = basketRepository.findById(basketId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Basket not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found"));

        basket.addProduct(product, quantity);

        return basketRepository.save(basket);
    }
}