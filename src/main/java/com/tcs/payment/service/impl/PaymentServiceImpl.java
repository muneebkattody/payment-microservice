package com.tcs.payment.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tcs.payment.domain.entity.Payment;
import com.tcs.payment.repository.PaymentRepository;
import com.tcs.payment.service.PaymentService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository repository;

    @Override
    public Payment createPayment(Payment payment) {
        if (payment.getPaymentReference() == null || payment.getPaymentReference().isBlank()) {
            payment.setPaymentReference("PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        payment.setStatus("CREATED");
        payment.setCreatedAt(LocalDateTime.now());
        return repository.save(payment);
    }

    @Override
    public Payment getByReference(String paymentReference) {
        return repository.findByPaymentReference(paymentReference);
    }

    @Override
    public List<Payment> getByConsumer(Long consumerId) {
        return repository.findByConsumerId(consumerId);
    }

    @Override
    public Payment markCompleted(String paymentReference) {
        Payment p = repository.findByPaymentReference(paymentReference);
        if (p != null) {
            p.setStatus("COMPLETED");
            p.setPaidAt(LocalDateTime.now());
            repository.save(p);
        }
        return p;
    }
}
