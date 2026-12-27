package com.jimas13.basket.infrastructure.persistence.repositories;

import com.jimas13.basket.application.ports.BasketRepository;
import com.jimas13.basket.domain.basket.Basket;
import com.jimas13.basket.domain.basket.BasketItem;
import com.jimas13.basket.domain.product.Product;

import com.jimas13.basket.infrastructure.persistence.entities.BasketEntity;
import com.jimas13.basket.infrastructure.persistence.entities.BasketItemEntity;
import com.jimas13.basket.infrastructure.persistence.entities.ProductEntity;

import jakarta.persistence.EntityManager;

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

        BasketEntity entity;

        if (basket.getId() == null) {
            entity = new BasketEntity();
            entityManager.persist(entity);
        } else {
            entity = entityManager.find(
                    BasketEntity.class,
                    basket.getId()
            );

            if (entity == null) {
                throw new IllegalArgumentException("Basket not found");
            }

            entity.clearItems();

            // Delete existing orphaned items before inserting replacements.
            entityManager.flush();
        }

        for (BasketItem item : basket.getItems()) {

            ProductEntity productEntity = entityManager.find(
                    ProductEntity.class,
                    item.getProduct().getId()
            );

            if (productEntity == null) {
                throw new IllegalArgumentException(
                        "Product not found: " + item.getProduct().getId()
                );
            }

            BasketItemEntity itemEntity = new BasketItemEntity(
                    entity,
                    productEntity,
                    item.getQuantity(),
                    item.getUnitPrice()
            );

            entity.addItem(itemEntity);
        }

        entityManager.flush();

        return toDomain(entity);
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