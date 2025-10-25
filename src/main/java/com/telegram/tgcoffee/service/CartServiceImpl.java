package com.telegram.tgcoffee.service;

import com.telegram.tgcoffee.entity.*;
import com.telegram.tgcoffee.entity.enums.OrderType;
import com.telegram.tgcoffee.repository.CartItemRepository;
import com.telegram.tgcoffee.repository.CartRepository;
import com.telegram.tgcoffee.service.interfaces.CartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashSet;

@Component
@RequiredArgsConstructor
@Slf4j
public class CartServiceImpl implements CartService {
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;

    @Transactional
    public Cart getOrCreateActiveCart(User customer) {
        return cartRepository.findFirstByCustomerAndActiveTrueOrderByIdDesc(customer)
                .orElseGet(() -> {
                    Cart c = Cart.builder()
                            .customer(customer)
                            .type(OrderType.PICKUP)
                            .build();
                    // гарантия не-null
                    if (c.getItems() == null) c.setItems(new LinkedHashSet<>());
                    if (c.getTotals() == null) c.setTotals(new Totals(ZERO, ZERO, ZERO));
                    c.setActive(true);
                    return cartRepository.save(c);
                });
    }

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    @Transactional
    public Cart addItem(Cart cart, MenuItem menuItem, Variant variant, int qty) {
        BigDecimal line = menuItem.getBasePrice();
        if (variant != null && variant.getPriceDelta() != null) line = line.add(variant.getPriceDelta());
        line = line.multiply(BigDecimal.valueOf(qty));

        var item = CartItem.builder()
                .cart(cart)
                .menuItem(menuItem)
                .variant(variant)
                .qty(qty)
                .linePrice(line)
                .build();

        cart.getItems().add(cartItemRepository.save(item));

        // пересчёт totals
        BigDecimal itemsSum = cart.getItems().stream()
                .map(CartItem::getLinePrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (cart.getTotals() == null) cart.setTotals(new Totals());
        cart.getTotals().setItems(itemsSum);
        BigDecimal discount = cart.getTotals().getDiscount() == null ? BigDecimal.ZERO : cart.getTotals().getDiscount();
        cart.getTotals().setDiscount(discount);
        cart.getTotals().setTotal(itemsSum.subtract(discount));

        return cartRepository.save(cart);
    }

    @Transactional
    public void cancelActiveCart(User customer) {
        cartRepository.findFirstByCustomerAndActiveTrueOrderByIdDesc(customer).ifPresent(cart -> {
            cart.setActive(false);
            cartRepository.save(cart);
        });
    }
}
