package com.jimas13.basket;

import com.jimas13.basket.application.basket.BasketService;
import com.jimas13.basket.application.exceptions.BasketNotFoundException;
import com.jimas13.basket.application.ports.*;
import com.jimas13.basket.domain.basket.Basket;
import com.jimas13.basket.domain.product.Product;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BasketServiceTests {

    private BasketRepository basketRepository;
    private ProductRepository productRepository;
    private TransactionManager transactionManager;

    private BasketService basketService;

    @BeforeEach
    void setUp() {

        basketRepository = mock(BasketRepository.class);
        productRepository = mock(ProductRepository.class);

        // Execute the operation directly.
        // We are not testing Spring transaction management here.
        transactionManager = new TransactionManager() {
            @Override
            public <T> T execute(Supplier<T> operation) {
                return operation.get();
            }
        };

        basketService = new BasketService(
                basketRepository,
                productRepository,
                transactionManager
        );
    }

    @Test
    void shouldAddProductToBasket() {

        // Arrange
        Basket basket = new Basket(1L);

        Product product = new Product(
                10L,
                "Keyboard",
                "Mechanical keyboard",
                new BigDecimal("79.99")
        );

        when(basketRepository.findById(1L))
                .thenReturn(Optional.of(basket));

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        when(basketRepository.save(any(Basket.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Basket result = basketService.addProduct(1L, 10L, 2);

        // Assert
        assertEquals(1, result.getItems().size());

        assertEquals(2, result.getItems().get(0).getQuantity());

        assertEquals(
                new BigDecimal("159.98"),
                result.calculateTotal()
        );

        verify(basketRepository).save(basket);
    }

    @Test
    void shouldThrowWhenBasketDoesNotExist() {

        when(basketRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                BasketNotFoundException.class,
                () -> basketService.addProduct(1L, 10L, 2)
        );

        verify(productRepository, never()).findById(anyLong());
        verify(basketRepository, never()).save(any());
    }
}