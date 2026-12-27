package com.jimas13.basket.api.dto.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AddProductToBasketRequest(

        @NotNull
        Long productId,

        @Positive
        int quantity

) {}