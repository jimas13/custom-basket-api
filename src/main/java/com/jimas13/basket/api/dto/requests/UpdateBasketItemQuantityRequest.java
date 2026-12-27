package com.jimas13.basket.api.dto.requests;

import jakarta.validation.constraints.Positive;

public record UpdateBasketItemQuantityRequest(

        @Positive
        int quantity

) {}