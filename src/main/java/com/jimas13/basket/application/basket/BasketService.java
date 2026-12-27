package com.jimas13.basket.application.basket;

import com.jimas13.basket.application.exceptions.BasketNotFoundException;
import com.jimas13.basket.application.exceptions.ProductNotFoundException;
import com.jimas13.basket.application.ports.BasketRepository;
import com.jimas13.basket.application.ports.ProductRepository;
import com.jimas13.basket.application.ports.TransactionManager;

import com.jimas13.basket.domain.basket.Basket;
import com.jimas13.basket.domain.product.Product;

public class BasketService {

    private final BasketRepository basketRepository;
    private final ProductRepository productRepository;
    private final TransactionManager transactionManager;

    public BasketService(
            BasketRepository basketRepository,
            ProductRepository productRepository,
            TransactionManager transactionManager) {

        this.basketRepository = basketRepository;
        this.productRepository = productRepository;
        this.transactionManager = transactionManager;
    }

    public Basket createBasket() {

        return transactionManager.execute(() -> {
            Basket basket = new Basket(null);
            return basketRepository.save(basket);
        });
    }

    public Basket getBasket(Long basketId) {

        return transactionManager.execute(() ->
                basketRepository.findById(basketId)
                        .orElseThrow(() ->
                                new IllegalArgumentException("Basket not found"))
        );
    }

    public Basket addProduct(
            Long basketId,
            Long productId,
            int quantity) {

        return transactionManager.execute(() -> {

            Basket basket = findBasket(basketId);
            Product product = findProduct(productId);

            basket.addProduct(product, quantity);

            return basketRepository.save(basket);
        });
    }

    public Basket removeProduct(
            Long basketId,
            Long productId) {

        return transactionManager.execute(() -> {

            Basket basket = findBasket(basketId);

            basket.removeProduct(productId);

            return basketRepository.save(basket);
        });
    }

    public Basket updateQuantity(
            Long basketId,
            Long productId,
            int quantity) {

        return transactionManager.execute(() -> {

            Basket basket = findBasket(basketId);

            basket.updateQuantity(productId, quantity);

            return basketRepository.save(basket);
        });
    }

    private Basket findBasket(Long basketId) {

        return basketRepository.findById(basketId)
                .orElseThrow(() ->
                        new BasketNotFoundException(basketId));
    }

    private Product findProduct(Long productId) {

        return productRepository.findById(productId)
                .orElseThrow(() ->
                        new ProductNotFoundException(productId));
    }
}