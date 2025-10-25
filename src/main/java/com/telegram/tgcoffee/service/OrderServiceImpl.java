package com.telegram.tgcoffee.service;

import com.telegram.tgcoffee.entity.*;
import com.telegram.tgcoffee.entity.enums.OrderStatus;
import com.telegram.tgcoffee.entity.enums.OrderType;
import com.telegram.tgcoffee.entity.enums.PaymentStatus;
import com.telegram.tgcoffee.repository.OrderItemRepository;
import com.telegram.tgcoffee.repository.OrderRepository;
import com.telegram.tgcoffee.service.interfaces.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    @Override
    @Transactional
    public Order createFromCart(Cart cart) {
        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new IllegalStateException("Cart is empty");
        }
        if (cart.getTotals() == null) {
            cart.setTotals(new Totals(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO));
        }

        Order order = Order.builder()
                .customer(cart.getCustomer())
                .type(cart.getType() == null ? OrderType.PICKUP : cart.getType())
                .status(OrderStatus.CREATED)
                .paymentStatus(PaymentStatus.PENDING)
                .totals(new Totals(
                        nz(cart.getTotals().getItems()),
                        nz(cart.getTotals().getDiscount()),
                        nz(cart.getTotals().getTotal())
                ))
                .sourceCartId(cart.getId()) // <-- запомнили cart
                .build();

        order = orderRepository.save(order);

        for (CartItem ci : cart.getItems()) {
            OrderItem oi = OrderItem.builder()
                    .order(order)
                    .menuItem(ci.getMenuItem())
                    .variant(ci.getVariant())
                    .qty(ci.getQty())
                    .linePrice(ci.getLinePrice())
                    .build();
            orderItemRepository.save(oi);
            order.getItems().add(oi);
        }

        // ВАЖНО: больше НЕ деактивируем cart здесь.
        // cart.setActive(false);  <-- УДАЛЕНО

        return order;
    }

    private BigDecimal nz(BigDecimal v) { return v == null ? BigDecimal.ZERO : v; }
}
