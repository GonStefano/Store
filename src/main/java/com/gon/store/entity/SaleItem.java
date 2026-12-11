package com.gon.store.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "SALE_ITEM",
        uniqueConstraints = @UniqueConstraint(name = "uk_sale_item_sale_vg", columnNames = {"SALE_ID", "VIDEOGAME_ID"}),
        indexes = {
            @Index(name = "idx_sale_item_sale_id", columnList = "SALE_ID"),
            @Index(name = "idx_sale_item_videogame_id", columnList = "VIDEOGAME_ID")
        }
)
public class SaleItem {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sale_item_seq")
    @SequenceGenerator(name = "sale_item_seq", sequenceName = "sale_item_seq", allocationSize = 50)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SALE_ID", nullable = false)
    private Sale sale;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "VIDEOGAME_ID", nullable = false)
    private VideoGame videogame;

    @Column(name = "QUANTITY", nullable = false)
    private Integer quantity;

    @Column(name = "UNIT_PRICE", nullable = false, precision = 10, scale = 2)
    private BigDecimal  unitPrice;

    public SaleItem() {
    }

    public SaleItem(Sale sale, VideoGame videogame, Integer quantity, BigDecimal unitPrice) {
        this.sale = sale;
        this.videogame = videogame;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Sale getSale() {
        return sale;
    }

    public void setSale(Sale sale) {
        this.sale = sale;
    }

    public VideoGame getVideogame() {
        return videogame;
    }

    public void setVideogame(VideoGame videogame) {
        this.videogame = videogame;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }


    

}
