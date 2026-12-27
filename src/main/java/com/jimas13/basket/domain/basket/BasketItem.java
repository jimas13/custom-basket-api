package com.jimas13.basket.domain.basket;

import com.jimas13.basket.domain.product.Product;
import java.math.BigDecimal;

public class BasketItem {

    private final Product product;
    private int quantity;
    private final BigDecimal unitPrice;

    public BasketItem(
            Product product,
            int quantity,
            BigDecimal unitPrice) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero");
        }

        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public BasketItem(Product product, int quantity) {
        this(product, quantity, product.getPrice());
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

    public void increaseQuantity(int quantity) {
        this.quantity += quantity;
    }

    public void updateQuantity(int quantity) {
        this.quantity = quantity;
    }
}