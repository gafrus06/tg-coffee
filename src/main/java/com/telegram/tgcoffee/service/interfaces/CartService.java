package com.telegram.tgcoffee.service.interfaces;

import com.telegram.tgcoffee.entity.Cart;
import com.telegram.tgcoffee.entity.MenuItem;
import com.telegram.tgcoffee.entity.User;
import com.telegram.tgcoffee.entity.Variant;

public interface CartService {
    Cart getOrCreateActiveCart(User customer);
    Cart addItem(Cart cart, MenuItem menuItem, Variant variant, int qty);
    void cancelActiveCart(User customer);
}
