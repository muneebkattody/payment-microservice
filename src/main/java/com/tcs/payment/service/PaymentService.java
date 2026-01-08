package com.tcs.payment.service;

import java.util.List;

import com.tcs.payment.domain.entity.Payment;

public interface PaymentService {
    Payment createPayment(Payment payment);
    Payment getByReference(String paymentReference);
    List<Payment> getByConsumer(Long consumerId);
    Payment markCompleted(String paymentReference);
}
