package com.tcs.payment.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tcs.payment.domain.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByConsumerId(Long consumerId);
    Payment findByPaymentReference(String paymentReference);
}
