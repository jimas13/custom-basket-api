package com.jimas13.basket.api.controllers;

import com.jimas13.basket.api.dto.requests.CreateProductRequest;
import com.jimas13.basket.api.dto.responses.ProductResponse;
import com.jimas13.basket.api.mappers.ProductResponseMapper;
import com.jimas13.basket.application.product.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@Tag(
        name = "Products",
        description = "Operations for managing products"
)
public class ProductController {

    private final ProductService productService;
    private final ProductResponseMapper mapper;

    public ProductController(
            ProductService productService,
            ProductResponseMapper mapper) {

        this.productService = productService;
        this.mapper = mapper;
    }

    @PostMapping
    @Operation(
            summary = "Create a product",
            description = "Creates a new product in the catalog."
    )
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody CreateProductRequest request) {

        var product = productService.createProduct(
                request.name(),
                request.description(),
                request.price()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(mapper.toResponse(product));
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get a product",
            description = "Retrieves a product using its identifier."
    )
    public ResponseEntity<ProductResponse> getProduct(
            @PathVariable Long id) {

        var product = productService.getProduct(id);

        return ResponseEntity.ok(mapper.toResponse(product));
    }

    @GetMapping
    @Operation(
            summary = "Get all products",
            description = "Retrieves a list of all products"
    )
    public ResponseEntity<List<ProductResponse>> getProducts() {

        var products = productService.getProducts()
                .stream()
                .map(mapper::toResponse)
                .toList();

        return ResponseEntity.ok(products);
    }
}