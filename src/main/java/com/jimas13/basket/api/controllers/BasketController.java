package com.jimas13.basket.api.controllers;

import com.jimas13.basket.api.dto.requests.AddProductToBasketRequest;
import com.jimas13.basket.api.dto.requests.UpdateBasketItemQuantityRequest;
import com.jimas13.basket.api.dto.responses.BasketResponse;
import com.jimas13.basket.api.mappers.BasketResponseMapper;
import com.jimas13.basket.application.basket.BasketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/baskets")
@Tag(
     name = "Baskets",
        description = "Operations for managing baskets"
)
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
    @Operation(
            summary = "Create a basket",
            description = "Creates a new basket in the database"
    )
    public ResponseEntity<BasketResponse> createBasket() {

        var basket = basketService.createBasket();

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(mapper.toResponse(basket));
    }

    @GetMapping("/{basketId}")
    @Operation(
            summary = "Get a basket",
            description = "Retrieves a basket using its identifier"
    )
    public ResponseEntity<BasketResponse> getBasket(
            @PathVariable Long basketId) {

        var basket = basketService.getBasket(basketId);

        return ResponseEntity.ok(mapper.toResponse(basket));
    }

    @PostMapping("/{basketId}/items")
    @Operation(
            summary = "Add a product to a basket",
            description = "Add a product to a basket using its identifier"
    )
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
    @Operation(
            summary = "Update quantity of item in basket",
            description = "Updates the quantity of an item based on an identifier from a basket"
    )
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
    @Operation(
            summary = "Delete an item from a basket",
            description = "Removes an item from a basket based on an identifier"
    )
    public ResponseEntity<BasketResponse> removeProduct(
            @PathVariable Long basketId,
            @PathVariable Long productId) {

        var basket = basketService.removeProduct(basketId, productId);

        return ResponseEntity.ok(mapper.toResponse(basket));
    }
}