package com.jimas13.basket.api.dto.responses;

import java.math.BigDecimal;

public record BasketItemResponse(
        Long productId,
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal subtotal
) {}