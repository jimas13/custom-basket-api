package com.jimas13.basket.infrastructure.persistence.repositories;

import com.jimas13.basket.application.ports.ProductRepository;
import com.jimas13.basket.domain.product.Product;
import com.jimas13.basket.infrastructure.persistence.entities.ProductEntity;

import jakarta.persistence.EntityManager;

import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public class JpaProductRepository implements ProductRepository {

    private final EntityManager entityManager;

    public JpaProductRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Optional<Product> findById(Long id) {

        ProductEntity entity =
                entityManager.find(ProductEntity.class, id);

        return Optional.ofNullable(entity)
                .map(this::toDomain);
    }

    @Override
    public List<Product> findAll() {

        return entityManager
                .createQuery(
                        "SELECT p FROM ProductEntity p ORDER BY p.id",
                        ProductEntity.class
                )
                .getResultList()
                .stream()
                .map(this::toDomain)
                .toList();
    }
    @Override
    public Product save(Product product) {

        ProductEntity entity;

        if (product.getId() == null) {
            entity = new ProductEntity();
            entityManager.persist(entity);
        } else {
            entity = entityManager.find(
                    ProductEntity.class,
                    product.getId()
            );

            if (entity == null) {
                throw new IllegalArgumentException("Product not found");
            }
        }

        entity.setName(product.getName());
        entity.setDescription(product.getDescription());
        entity.setPrice(product.getPrice());

        entityManager.flush();

        return toDomain(entity);
    }

    private Product toDomain(ProductEntity entity) {
        return new Product(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getPrice()
        );
    }
}