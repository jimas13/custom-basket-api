package com.jimas13.basket.domain.basket;

import com.jimas13.basket.domain.product.Product;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Basket {

    private final Long id;
    private final List<BasketItem> items = new ArrayList<>();

    public Basket(Long id) {
        this.id = id;
    }
    public Basket(Long id, List<BasketItem> items) {
        this.id = id;
        this.items.addAll(items);
    }
    public Long getId() {
        return id;
    }

    public List<BasketItem> getItems() {
        return List.copyOf(items);
    }

    public void addProduct(Product product, int quantity) {

        Objects.requireNonNull(product, "Product cannot be null");

        var existingItem = items.stream()
                .filter(item ->
                        Objects.equals(
                                item.getProduct().getId(),
                                product.getId()
                        )
                )
                .findFirst();

        if (existingItem.isPresent()) {
            existingItem.get().increaseQuantity(quantity);
        } else {
            items.add(new BasketItem(product, quantity));
        }
    }
    public void removeProduct(Long productId) {
        items.removeIf(item ->
                item.getProduct().getId().equals(productId));
    }

    public void updateQuantity(Long productId, int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero");
        }

        BasketItem item = items.stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not in basket"));

        item.updateQuantity(quantity);
    }

    public BigDecimal calculateTotal() {
        return items.stream()
                .map(BasketItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}