package com.learnspring.demo.service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.Map;

@Service
public class PayPalService {
    private final String baseUrl;
    private final String clientId;
    private final String clientSecret;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public PayPalService(
            @Value("${paypal.base-url}") String baseUrl,
            @Value("${paypal.client-id}") String clientId,
            @Value("${paypal.client-secret}") String clientSecret,
            ObjectMapper objectMapper) {
        this.baseUrl = baseUrl;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.objectMapper = objectMapper;
        this.restClient = RestClient.builder().build();
    }

    public ObjectNode createOrder(BigDecimal amount, String currency) {
        validateConfigured();
        if (amount == null || amount.signum() <= 0 || amount.scale() > 2) {
            throw new IllegalArgumentException("Amount must be positive and have at most two decimal places");
        }
        if (currency == null || !currency.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Currency must be a three-letter uppercase code");
        }
        Map<String, Object> payload = Map.of(
                "intent", "CAPTURE",
                "purchase_units", new Object[]{Map.of("amount", Map.of(
                        "currency_code", currency,
                        "value", amount.toPlainString()))});
        ObjectNode response = restClient.post().uri(baseUrl + "/v2/checkout/orders")
                .headers(headers -> headers.setBearerAuth(accessToken()))
                .contentType(MediaType.APPLICATION_JSON).body(payload)
                .retrieve().body(ObjectNode.class);
        if (response == null) throw new IllegalStateException("PayPal returned an empty order response");
        return response;
    }

    public ObjectNode captureOrder(String orderId) {
        validateConfigured();
        if (orderId == null || !orderId.matches("[A-Za-z0-9-]{1,64}")) {
            throw new IllegalArgumentException("Invalid PayPal order ID");
        }
        ObjectNode response = restClient.post().uri(baseUrl + "/v2/checkout/orders/{orderId}/capture", orderId)
                .headers(headers -> headers.setBearerAuth(accessToken()))
                .contentType(MediaType.APPLICATION_JSON).body(Map.of())
                .retrieve().body(ObjectNode.class);
        if (response == null) throw new IllegalStateException("PayPal returned an empty capture response");
        return response;
    }

    private String accessToken() {
        JsonNode token = restClient.post().uri(baseUrl + "/v1/oauth2/token")
                .headers(headers -> headers.setBasicAuth(clientId, clientSecret))
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body("grant_type=client_credentials")
                .retrieve().body(JsonNode.class);
        if (token == null || token.path("access_token").asText().isBlank()) {
            throw new IllegalStateException("PayPal did not return an access token");
        }
        return token.path("access_token").asText();
    }

    private void validateConfigured() {
        if (clientId.isBlank() || clientSecret.isBlank()) {
            throw new IllegalStateException("Set PAYPAL_CLIENT_ID and PAYPAL_CLIENT_SECRET before using PayPal");
        }
    }
}
