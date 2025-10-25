package com.telegram.tgcoffee.service.interfaces;

import com.telegram.tgcoffee.entity.Order;
import com.telegram.tgcoffee.entity.Payment;
import com.telegram.tgcoffee.entity.enums.PaymentMethod;

public interface PaymentService {
    Payment createPendingPayment(Order order, PaymentMethod method);
    Payment startYooKassaPayment(Long paymentId);
    void markSucceededByProviderId(String providerPaymentId);
    Payment getById(Long id);
}
