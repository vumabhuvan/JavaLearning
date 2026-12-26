package com.learnspring.demo.controller;

import tools.jackson.databind.node.ObjectNode;
import com.learnspring.demo.service.PayPalService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/paypal")
public class PayPalController {
    private final PayPalService payPalService;

    public PayPalController(PayPalService payPalService) {
        this.payPalService = payPalService;
    }

    @PostMapping("/orders")
    public ObjectNode createOrder(@RequestBody CreateOrderRequest request) {
        return payPalService.createOrder(request.amount(), request.currency());
    }

    @PostMapping("/orders/{orderId}/capture")
    public ObjectNode captureOrder(@PathVariable String orderId) {
        return payPalService.captureOrder(orderId);
    }

    public record CreateOrderRequest(BigDecimal amount, String currency) {}
}
