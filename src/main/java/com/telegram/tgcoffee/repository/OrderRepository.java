package com.telegram.tgcoffee.repository;

import com.telegram.tgcoffee.entity.Order;
import com.telegram.tgcoffee.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
}
