package com.jimas13.basket.api.dto.responses;

import java.math.BigDecimal;
import java.util.List;

public record BasketResponse(
        Long id,
        List<BasketItemResponse> items,
        BigDecimal total
) {}