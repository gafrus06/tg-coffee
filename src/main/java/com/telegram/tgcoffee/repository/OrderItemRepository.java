package com.telegram.tgcoffee.repository;

import com.telegram.tgcoffee.entity.OrderItem;
import com.telegram.tgcoffee.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {}

