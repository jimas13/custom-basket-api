package com.jimas13.basket;

import com.jimas13.basket.domain.basket.Basket;
import com.jimas13.basket.domain.product.Product;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class BasketTests {

    @Test
    void shouldCalculateTotalCorrectly() {

        // Arrange
        Basket basket = new Basket(1L);

        Product keyboard = new Product(
                10L,
                "Keyboard",
                "Mechanical keyboard",
                new BigDecimal("79.99")
        );

        Product mouse = new Product(
                20L,
                "Mouse",
                "Wireless mouse",
                new BigDecimal("29.99")
        );

        // Act
        basket.addProduct(keyboard, 2);
        basket.addProduct(mouse, 1);

        // Assert
        assertEquals(
                new BigDecimal("189.97"),
                basket.calculateTotal()
        );
    }

    @Test
    void shouldRejectInvalidQuantity() {

        Basket basket = new Basket(1L);

        Product product = new Product(
                10L,
                "Keyboard",
                "Mechanical keyboard",
                new BigDecimal("79.99")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> basket.addProduct(product, 0)
        );
    }
}