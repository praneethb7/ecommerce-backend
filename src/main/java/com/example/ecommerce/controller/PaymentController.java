package com.example.ecommerce.controller;

import com.example.ecommerce.model.Payment;
import com.example.ecommerce.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.ecommerce.service.MockPaymentService;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private MockPaymentService mockPaymentService;

    @PostMapping("/create")
    public Payment createPayment(@RequestParam String orderId,
                                 @RequestParam Double amount) {

        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setAmount(amount);
        payment.setStatus("PENDING");

        Payment savedPayment = paymentRepository.save(payment);

        // trigger mock webhook async
        mockPaymentService.triggerMockWebhook(orderId);

        return savedPayment;
    }
}
