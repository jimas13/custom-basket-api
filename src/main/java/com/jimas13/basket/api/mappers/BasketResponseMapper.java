package com.jimas13.basket.api.mappers;

import com.jimas13.basket.api.dto.responses.BasketItemResponse;
import com.jimas13.basket.api.dto.responses.BasketResponse;
import com.jimas13.basket.domain.basket.Basket;
import com.jimas13.basket.domain.basket.BasketItem;

import java.util.List;

public class BasketResponseMapper {

    public BasketResponse toResponse(Basket basket) {

        List<BasketItemResponse> items = basket.getItems()
                .stream()
                .map(this::toItemResponse)
                .toList();

        return new BasketResponse(
                basket.getId(),
                items,
                basket.calculateTotal()
        );
    }

    private BasketItemResponse toItemResponse(BasketItem item) {

        return new BasketItemResponse(
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getSubtotal()
        );
    }
}