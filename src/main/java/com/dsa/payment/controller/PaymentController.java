package com.dsa.payment.controller;

import com.dsa.payment.service.PaymentProcessorService;
import com.dsa.payment.service.dto.PaymentRequest;
import com.dsa.payment.service.dto.PaymentResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentProcessorService paymentProcessorService;

    @PostMapping("/process")
    public ResponseEntity<String> processPayments(
            @RequestParam(value = "filePath", required = false, defaultValue = "documents/dsa/auro/payments.xlsx") String filePath) {
        try {
            String result = paymentProcessorService.processPayments(filePath);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error processing payments: " + e.getMessage());
        }
    }

    @PostMapping("/submit")
    public ResponseEntity<?> submitSinglePayment(@RequestBody PaymentRequest request) {
        try {
            PaymentResponse response = paymentProcessorService.processSinglePayment(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to submit payment: " + e.getMessage());
        }
    }
}
