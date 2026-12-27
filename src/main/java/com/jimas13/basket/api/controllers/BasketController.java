package com.jimas13.basket.api.controllers;

import com.jimas13.basket.api.dto.requests.AddProductToBasketRequest;
import com.jimas13.basket.api.dto.requests.UpdateBasketItemQuantityRequest;
import com.jimas13.basket.api.dto.responses.BasketResponse;
import com.jimas13.basket.api.mappers.BasketResponseMapper;
import com.jimas13.basket.application.basket.BasketService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/baskets")
public class BasketController {

    private final BasketService basketService;
    private final BasketResponseMapper mapper;

    public BasketController(
            BasketService basketService,
            BasketResponseMapper mapper) {

        this.basketService = basketService;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<BasketResponse> createBasket() {

        var basket = basketService.createBasket();

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(mapper.toResponse(basket));
    }

    @GetMapping("/{basketId}")
    public ResponseEntity<BasketResponse> getBasket(
            @PathVariable Long basketId) {

        var basket = basketService.getBasket(basketId);

        return ResponseEntity.ok(mapper.toResponse(basket));
    }

    @PostMapping("/{basketId}/items")
    public ResponseEntity<BasketResponse> addProduct(
            @PathVariable Long basketId,
            @Valid @RequestBody AddProductToBasketRequest request) {

        var basket = basketService.addProduct(
                basketId,
                request.productId(),
                request.quantity()
        );

        return ResponseEntity.ok(mapper.toResponse(basket));
    }

    @PutMapping("/{basketId}/items/{productId}")
    public ResponseEntity<BasketResponse> updateQuantity(
            @PathVariable Long basketId,
            @PathVariable Long productId,
            @Valid @RequestBody UpdateBasketItemQuantityRequest request) {

        var basket = basketService.updateQuantity(
                basketId,
                productId,
                request.quantity()
        );

        return ResponseEntity.ok(mapper.toResponse(basket));
    }

    @DeleteMapping("/{basketId}/items/{productId}")
    public ResponseEntity<BasketResponse> removeProduct(
            @PathVariable Long basketId,
            @PathVariable Long productId) {

        var basket = basketService.removeProduct(basketId, productId);

        return ResponseEntity.ok(mapper.toResponse(basket));
    }
}