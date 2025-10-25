package com.telegram.tgcoffee.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "cart_item")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CartItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false) @JoinColumn(name = "cart_id")
    private Cart cart;

    @ManyToOne(optional = false) @JoinColumn(name = "menu_item_id")
    private MenuItem menuItem;

    @ManyToOne @JoinColumn(name = "variant_id")
    private Variant variant; // nullable

    @Column(nullable = false)
    private Integer qty;

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal linePrice;
}