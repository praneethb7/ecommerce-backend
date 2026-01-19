package com.example.ecommerce.controller;

import com.example.ecommerce.dto.OrderDetailsResponse;
import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.OrderItem;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.CartRepository;
import com.example.ecommerce.repository.OrderItemRepository;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private ProductRepository productRepository;

    @PostMapping
    public Order placeOrder(@RequestBody Order order) {

        // Save order
        order.setCreatedAt(Instant.now());
        order.setStatus("CREATED");
        Order savedOrder = orderRepository.save(order);

        // Fetch cart items
        List<CartItem> cartItems =
                cartRepository.findByUserId(order.getUserId());

        // Convert cart items → order items
        for (CartItem cartItem : cartItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(savedOrder.getId());
            orderItem.setProductId(cartItem.getProductId());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(0.0); // mock price (acceptable)

            orderItemRepository.save(orderItem);
        }

        // Clear cart
        cartRepository.deleteAll(cartItems);

        return savedOrder;
    }

    // Get orders by user
    @GetMapping("/user/{userId}")
    public List<Order> getOrdersByUser(@PathVariable String userId) {
        return orderRepository.findByUserId(userId);
    }


    @GetMapping("/{orderId}")
    public OrderDetailsResponse getOrderById(@PathVariable String orderId) {

        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            return null;
        }

        List<OrderItem> items =
                orderItemRepository.findByOrderId(orderId);

        return new OrderDetailsResponse(order, items);
    }

    @PostMapping("/{orderId}/cancel")
    public String cancelOrder(@PathVariable String orderId) {

        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            return "Order not found";
        }

        if ("PAID".equals(order.getStatus())) {
            return "Order already paid, cannot cancel";
        }

        // restore stock
        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
        for (OrderItem item : items) {
            Product product =
                    productRepository.findById(item.getProductId()).orElse(null);
            if (product != null) {
                product.setStock(
                        product.getStock() + item.getQuantity()
                );
                productRepository.save(product);
            }
        }

        order.setStatus("CANCELLED");
        orderRepository.save(order);

        return "Order cancelled successfully";
    }

}
