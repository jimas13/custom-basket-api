package com.jimas13.basket.api.mappers;

import com.jimas13.basket.api.dto.responses.ProductResponse;
import com.jimas13.basket.domain.product.Product;

public class ProductResponseMapper {

    public ProductResponse toResponse(Product product) {

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice()
        );
    }
}