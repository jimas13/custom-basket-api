package com.jimas13.basket.domain.basket;

import com.jimas13.basket.domain.product.Product;

import java.math.BigDecimal;
import java.util.Objects;

public class BasketItem {

    private final Product product;
    private final BigDecimal unitPrice;
    private int quantity;

    public BasketItem(Product product, int quantity) {
        this(product, quantity, product.getPrice());
    }

    public BasketItem(
            Product product,
            int quantity,
            BigDecimal unitPrice) {

        this.product = Objects.requireNonNull(product);
        this.unitPrice = Objects.requireNonNull(unitPrice);

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        if (unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Unit price cannot be negative"
            );
        }

        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public void increaseQuantity(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        quantity = Math.addExact(quantity, amount);
    }

    public void updateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        this.quantity = quantity;
    }
}