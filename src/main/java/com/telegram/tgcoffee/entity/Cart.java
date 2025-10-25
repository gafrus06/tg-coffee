package com.telegram.tgcoffee.entity;

import com.telegram.tgcoffee.entity.enums.OrderType;
import jakarta.persistence.*;
import lombok.*;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "cart")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Cart {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false) @JoinColumn(name = "customer_id")
    private User customer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private OrderType type = OrderType.PICKUP;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<CartItem> items = new LinkedHashSet<>();

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    @Embedded
    private Totals totals;

    private String promoApplied;
}
