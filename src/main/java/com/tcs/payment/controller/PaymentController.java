package com.tcs.payment.controller;

import java.util.List;
import java.util.stream.Collectors;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.tcs.payment.domain.entity.Payment;
import com.tcs.payment.dto.request.CreatePaymentRequest;
import com.tcs.payment.dto.response.PaymentResponse;
import com.tcs.payment.service.PaymentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody CreatePaymentRequest req) {
        Payment p = new Payment(req.getPaymentReference(), req.getConsumerId(), req.getAmount(), req.getMethod(), null);
        Payment saved = paymentService.createPayment(p);
        PaymentResponse resp = map(saved);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/reference/{paymentReference}")
    public ResponseEntity<PaymentResponse> getByReference(@PathVariable String paymentReference) {
        Payment p = paymentService.getByReference(paymentReference);
        if (p == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(map(p));
    }

    @GetMapping("/consumer/{consumerId}")
    public ResponseEntity<List<PaymentResponse>> getByConsumer(@PathVariable Long consumerId) {
        List<Payment> list = paymentService.getByConsumer(consumerId);
        List<PaymentResponse> resp = list.stream().map(this::map).collect(Collectors.toList());
        return ResponseEntity.ok(resp);
    }

    @PutMapping("/reference/{paymentReference}/complete")
    public ResponseEntity<PaymentResponse> completePayment(@PathVariable String paymentReference) {
        Payment p = paymentService.markCompleted(paymentReference);
        if (p == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(map(p));
    }

    private PaymentResponse map(Payment p) {
        PaymentResponse r = new PaymentResponse();
        r.setPaymentReference(p.getPaymentReference());
        r.setConsumerId(p.getConsumerId());
        r.setAmount(p.getAmount());
        r.setMethod(p.getMethod());
        r.setStatus(p.getStatus());
        r.setCreatedAt(p.getCreatedAt());
        r.setPaidAt(p.getPaidAt());
        return r;
    }
}
