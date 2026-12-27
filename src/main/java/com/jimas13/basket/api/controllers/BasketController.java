package com.jimas13.basket.api.controllers;

import com.jimas13.basket.api.dto.requests.AddProductToBasketRequest;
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

    @PostMapping("/{basketId}/items")
    public ResponseEntity<BasketResponse> addProduct(
            @PathVariable Long basketId,
            @Valid @RequestBody AddProductToBasketRequest request) {

        var basket = basketService.addProduct(
                basketId,
                request.productId(),
                request.quantity()
        );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(mapper.toResponse(basket));
    }
}