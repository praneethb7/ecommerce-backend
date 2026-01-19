package com.example.ecommerce.controller;

import com.example.ecommerce.dto.WebhookRequest;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.Payment;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private OrderRepository orderRepository;

    @PostMapping("/payment")
    public void handlePaymentWebhook(@RequestBody WebhookRequest request) {

        Payment payment = paymentRepository.findByOrderId(request.getOrderId());
        if (payment != null) {
            payment.setStatus(request.getStatus());
            paymentRepository.save(payment);
        }

        Order order = orderRepository.findById(request.getOrderId()).orElse(null);
        if (order != null) {
            order.setStatus(
                    "SUCCESS".equals(request.getStatus()) ? "PAID" : "FAILED"
            );
            orderRepository.save(order);
        }
    }
}
