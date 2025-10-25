package com.telegram.tgcoffee.service.interfaces;

import com.telegram.tgcoffee.entity.Cart;
import com.telegram.tgcoffee.entity.Order;

public interface OrderService {
    Order createFromCart(Cart cart);
}
