package com.tcs.payment.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.tcs.payment.domain.entity.Payment;
import com.tcs.payment.dto.request.MarkBillPaidRequest;
import com.tcs.payment.dto.response.BillResponse;
import com.tcs.payment.dto.response.PaymentResponse;
import com.tcs.payment.service.PaymentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/bills")
@RequiredArgsConstructor
public class BillPaymentController {

    private final PaymentService paymentService;
    private final RestTemplate restTemplate;

    @Value("${bill.management.base-url}")
    private String billBaseUrl;

    @PutMapping("/{billNumber}/mark-paid")
    public ResponseEntity<?> markBillPaid(@PathVariable String billNumber, @RequestBody MarkBillPaidRequest req) {
        // fetch bill details from Bill Management service
        String getBillUrl = billBaseUrl + "/api/bills/" + billNumber;
        BillResponse bill;
        try {
            ResponseEntity<BillResponse> resp = restTemplate.getForEntity(getBillUrl, BillResponse.class);
            bill = resp.getBody();
            if (bill == null) return ResponseEntity.notFound().build();
        } catch (HttpClientErrorException.NotFound e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(503).body("Bill service unavailable: " + e.getMessage());
        }

        // create local Payment record
        Payment p = new Payment(req.getPaymentReference(), bill.getConsumerId(), req.getPaidAmount(), "EXTERNAL", "COMPLETED");
        p.setBillNumber(billNumber);
        try {
            if (req.getPaidAt() != null) {
                p.setPaidAt(LocalDateTime.parse(req.getPaidAt()));
            } else {
                p.setPaidAt(LocalDateTime.now());
            }
        } catch (DateTimeParseException ex) {
            p.setPaidAt(LocalDateTime.now());
        }
        Payment saved = paymentService.createPayment(p);

        // notify Bill Management service to mark the bill as paid
        String markUrl = billBaseUrl + "/api/bills/" + billNumber + "/mark-paid";
        try {
            HttpEntity<MarkBillPaidRequest> entity = new HttpEntity<>(req);
            ResponseEntity<String> resp = restTemplate.exchange(markUrl, HttpMethod.PUT, entity, String.class);
        } catch (HttpClientErrorException.Conflict e) {
            return ResponseEntity.status(409).body("Bill already paid");
        } catch (HttpClientErrorException.NotFound e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            // return saved payment but indicate remote update failure
            return ResponseEntity.status(502).body("Payment recorded but failed to update bill: " + e.getMessage());
        }

        PaymentResponse resp = new PaymentResponse();
        resp.setPaymentReference(saved.getPaymentReference());
        resp.setConsumerId(saved.getConsumerId());
        resp.setAmount(saved.getAmount());
        resp.setMethod(saved.getMethod());
        resp.setStatus(saved.getStatus());
        resp.setCreatedAt(saved.getCreatedAt());
        resp.setPaidAt(saved.getPaidAt());

        return ResponseEntity.ok(resp);
    }
}
