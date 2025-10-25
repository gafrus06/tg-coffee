package com.telegram.tgcoffee.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;


@Entity
@Table(name = "variant")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Variant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "menu_item_id")
    private MenuItem menuItem;

    @Column(nullable = false)
    private String name; // Small / Medium / Large

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal priceDelta;

    private Integer volumeMl; // для напитков; может быть null
}
