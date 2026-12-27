package com.jimas13.basket.infrastructure.persistence.repositories;

import com.jimas13.basket.application.ports.BasketRepository;
import com.jimas13.basket.domain.basket.Basket;
import com.jimas13.basket.domain.basket.BasketItem;
import com.jimas13.basket.domain.product.Product;

import com.jimas13.basket.infrastructure.persistence.entities.BasketEntity;
import com.jimas13.basket.infrastructure.persistence.entities.BasketItemEntity;
import com.jimas13.basket.infrastructure.persistence.entities.ProductEntity;

import jakarta.persistence.EntityManager;

import java.util.HashSet;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JpaBasketRepository implements BasketRepository {

    private final EntityManager entityManager;

    public JpaBasketRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Optional<Basket> findById(Long id) {

        BasketEntity entity =
                entityManager.find(BasketEntity.class, id);

        return Optional.ofNullable(entity)
                .map(this::toDomain);
    }

    @Override
    public Basket save(Basket basket) {

        BasketEntity basketEntity;

        if (basket.getId() == null) {

            // New basket
            basketEntity = new BasketEntity();

            entityManager.persist(basketEntity);

        } else {

            // Existing basket
            basketEntity = entityManager.find(
                    BasketEntity.class,
                    basket.getId()
            );

            if (basketEntity == null) {
                throw new IllegalStateException(
                        "Basket entity not found: " + basket.getId()
                );
            }
        }

        // Synchronize the domain state with the persistence state.
        synchronizeItems(basketEntity, basket);

        entityManager.flush();

        return toDomain(basketEntity);
    }

    private void synchronizeItems(
            BasketEntity basketEntity,
            Basket basket) {

        var existingItems = basketEntity.getItems();

        // Index existing persistence items by product ID.
        var existingByProductId = existingItems.stream()
                .collect(Collectors.toMap(
                        item -> item.getProduct().getId(),
                        Function.identity()
                ));

        // Track the products that should remain in the basket.
        var desiredProductIds = new HashSet<Long>();

        for (var domainItem : basket.getItems()) {

            var productId = domainItem.getProduct().getId();
            desiredProductIds.add(productId);

            var existingItem = existingByProductId.get(productId);

            if (existingItem != null) {
                // Existing item: update its quantity.
                existingItem.setQuantity(domainItem.getQuantity());
            } else {
                // New item: resolve the persistence product.
                var productEntity = entityManager.find(
                        ProductEntity.class,
                        productId
                );

                if (productEntity == null) {
                    throw new IllegalStateException(
                            "Product entity not found: " + productId
                    );
                }

                var newItem = new BasketItemEntity(
                        basketEntity,
                        productEntity,
                        domainItem.getQuantity(),
                        domainItem.getUnitPrice()
                );

                basketEntity.addItem(newItem);
            }
        }

        // Remove persistence items no longer present in the domain.
        var itemsToRemove = existingItems.stream()
                .filter(item ->
                        !desiredProductIds.contains(item.getProduct().getId())
                )
                .toList();

        itemsToRemove.forEach(basketEntity::removeItem);
    }

    private Basket toDomain(BasketEntity entity) {

        List<BasketItem> items = new ArrayList<>();

        for (BasketItemEntity itemEntity : entity.getItems()) {

            ProductEntity productEntity = itemEntity.getProduct();

            Product product = new Product(
                    productEntity.getId(),
                    productEntity.getName(),
                    productEntity.getDescription(),
                    productEntity.getPrice()
            );

            BasketItem item = new BasketItem(
                    product,
                    itemEntity.getQuantity(),
                    itemEntity.getUnitPrice()
            );

            items.add(item);
        }

        return new Basket(entity.getId(), items);
    }
}