package com.telegram.tgcoffee.entity;

import com.telegram.tgcoffee.entity.enums.PaymentMethod;
import com.telegram.tgcoffee.entity.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "payment")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "order_id")
    private Order order;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod method = PaymentMethod.YOOKASSA;

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal amount;

    @Builder.Default
    @Column(length = 3, nullable = false)
    private String currency = "RUB";

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status = PaymentStatus.PENDING;

    /** Идентификатор платежа в ЮKassa */
    @Column(length = 128)
    private String providerTxnId;

    /** URL, куда ведём клиента на оплату */
    @Column(length = 2048)
    private String approvalUrl;

    /** Чтобы по webhook знать кому писать */
    private Long telegramChatId;

    @Builder.Default
    @Column(nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @PrePersist
    private void prePersist() {
        if (createdAt == null) createdAt = OffsetDateTime.now();
        if (status == null)    status = PaymentStatus.PENDING;
        if (currency == null)  currency = "RUB";
        if (method == null)    method = PaymentMethod.YOOKASSA;
    }
}