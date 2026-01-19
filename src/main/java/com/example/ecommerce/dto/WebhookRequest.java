package com.example.ecommerce.dto;

import lombok.Data;

@Data
public class WebhookRequest {
    private String orderId;
    private String status;
}
