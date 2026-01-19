package com.example.ecommerce.service;

import com.example.ecommerce.dto.WebhookRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class MockPaymentService {

    @Autowired
    private RestTemplate restTemplate;

    public void triggerMockWebhook(String orderId) {
        new Thread(() -> {
            try {
                Thread.sleep(3000); // 3 seconds delay

                WebhookRequest request = new WebhookRequest();
                request.setOrderId(orderId);
                request.setStatus("SUCCESS"); // or FAILED

                restTemplate.postForObject(
                        "http://localhost:8080/api/webhooks/payment",
                        request,
                        Void.class
                );
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }
}
