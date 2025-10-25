package com.telegram.tgcoffee.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "order_item")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false) @JoinColumn(name = "order_id")
    private Order order;

    @ManyToOne(optional = false) @JoinColumn(name = "menu_item_id")
    private MenuItem menuItem;

    @ManyToOne @JoinColumn(name = "variant_id")
    private Variant variant;

    @Column(nullable = false)
    private Integer qty;

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal linePrice;
}
