package com.jimas13.basket.infrastructure.persistence.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(
        name = "basket_items",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_basket_product",
                        columnNames = {"basket_id", "product_id"}
                )
        }
)
public class BasketItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "basket_id", nullable = false)
    private BasketEntity basket;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private ProductEntity product;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", nullable = false, precision = 19, scale = 2)
    private BigDecimal unitPrice;

    protected BasketItemEntity() {
    }

    public BasketItemEntity(
            BasketEntity basket,
            ProductEntity product,
            Integer quantity,
            BigDecimal unitPrice) {

        this.basket = basket;
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public Long getId() {
        return id;
    }

    public BasketEntity getBasket() {
        return basket;
    }

    public ProductEntity getProduct() {
        return product;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}