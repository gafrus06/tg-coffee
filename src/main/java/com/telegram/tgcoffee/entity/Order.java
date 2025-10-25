package com.telegram.tgcoffee.entity;

import com.telegram.tgcoffee.entity.enums.OrderStatus;
import com.telegram.tgcoffee.entity.enums.OrderType;
import com.telegram.tgcoffee.entity.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "orders")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Order {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false) @JoinColumn(name = "customer_id")
    private User customer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private OrderStatus status = OrderStatus.CREATED;

    @Embedded
    private Totals totals;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @ElementCollection
    @CollectionTable(name = "order_promos", joinColumns = @JoinColumn(name = "order_id"))
    @Column(name = "promo_code")
    @Builder.Default
    private Set<String> promos = new LinkedHashSet<>();

    private OffsetDateTime etaAt;
    private String tableNumber;

    @Column(length = 512)
    private String comment;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<OrderItem> items = new LinkedHashSet<>();
    @Column(name = "source_cart_id")
    private Long sourceCartId;
}