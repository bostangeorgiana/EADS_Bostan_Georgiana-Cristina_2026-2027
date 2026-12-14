package com.example.vros.requests.internal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;

@RestController
@RequestMapping("/api/delivery-requests")
public class DeliveryRequestController {

    private final DeliveryRequestClient client;

    public DeliveryRequestController(DeliveryRequestClient client) {
        this.client = client;
    }

    @GetMapping
    public DeliveryRequestClient.Result findAll() {
        return client.findAll();
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody DeliveryRequestClient.Item item) {
        try {
            return ResponseEntity.ok(client.create(item));
        } catch (RestClientException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Fallback: serviciul de cereri nu raspunde. Cererea NU a fost salvata. Incearca mai tarziu.");
        }
    }
}