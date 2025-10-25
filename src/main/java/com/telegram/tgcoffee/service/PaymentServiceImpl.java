package com.telegram.tgcoffee.service;

import com.telegram.tgcoffee.entity.Order;
import com.telegram.tgcoffee.entity.Payment;
import com.telegram.tgcoffee.entity.enums.OrderStatus;
import com.telegram.tgcoffee.entity.enums.PaymentMethod;
import com.telegram.tgcoffee.entity.enums.PaymentStatus;
import com.telegram.tgcoffee.repository.CartRepository;
import com.telegram.tgcoffee.repository.OrderRepository;
import com.telegram.tgcoffee.repository.PaymentRepository;
import com.telegram.tgcoffee.rest.client.YooKassaClient;
import com.telegram.tgcoffee.service.interfaces.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final YooKassaClient yooKassaClient;

    @Value("${yookassa.return-url}") private String returnUrl;

    @Transactional
    public Payment createPendingPayment(Order order, PaymentMethod method) {
        // в этом проекте метод всегда YOOKASSA
        BigDecimal amount = order.getTotals().getTotal();
        Payment payment = Payment.builder()
                .order(order)
                .method(PaymentMethod.YOOKASSA)
                .amount(amount)
                .currency("RUB")
                .status(PaymentStatus.PENDING)
                .telegramChatId(order.getCustomer().getChatId())
                .build();
        return paymentRepository.save(payment);
    }

    /** Создать платёж в ЮKassa и получить confirmation_url. */
    @Transactional
    public Payment startYooKassaPayment(Long paymentId) {
        Payment p = paymentRepository.findById(paymentId).orElseThrow();

        // Собираем JSON по API ЮKassa
        BigDecimal amount = p.getAmount();
        long amountMinor = amount.movePointRight(2).longValueExact();

        var root = new com.fasterxml.jackson.databind.ObjectMapper().createObjectNode();
        var amountNode = root.putObject("amount");
        amountNode.put("value", String.format("%.2f", amount)); // "220.00"
        amountNode.put("currency", p.getCurrency());

        var conf = root.putObject("confirmation");
        conf.put("type", "redirect");
        conf.put("return_url", returnUrl); // куда вернёт после оплаты

        root.put("capture", true); // сразу списываем
        root.put("description", "CoffeeStart — заказ №" + p.getOrder().getId());

        // metadata — чтобы в webhook понять, чей это платёж
        var meta = root.putObject("metadata");
        meta.put("orderId", p.getOrder().getId());
        meta.put("paymentId", p.getId());
        meta.put("chatId", p.getTelegramChatId());

        var resp = yooKassaClient.createPayment(root.toString());

        String ykPaymentId = resp.get("id").asText();
        String confirmUrl = resp.get("confirmation").get("confirmation_url").asText();

        p.setProviderTxnId(ykPaymentId);
        p.setApprovalUrl(confirmUrl);
        paymentRepository.save(p);

        return p;
    }

    /** Отметить платёж как успешный и финализировать заказ. Вызывается из webhook. */
    @Transactional
    public void markSucceededByProviderId(String providerPaymentId) {
        Payment payment = paymentRepository.findByProviderTxnId(providerPaymentId).orElseThrow();
        if (payment.getStatus() == PaymentStatus.SUCCEEDED) return; // идемпотентность

        payment.setStatus(PaymentStatus.SUCCEEDED);
        paymentRepository.save(payment);

        var order = payment.getOrder();
        order.setPaymentStatus(PaymentStatus.SUCCEEDED);
        order.setStatus(OrderStatus.PAID);
        orderRepository.save(order);

        // деактивируем корзину (как обсуждали ранее)
        Long cartId = order.getSourceCartId();
        if (cartId != null) {
            cartRepository.findById(cartId).ifPresent(cart -> {
                cart.setActive(false);
                cartRepository.save(cart);
            });
        }
    }

    @Transactional(readOnly = true)
    public Payment getById(Long id) { return paymentRepository.findById(id).orElseThrow(); }
}

