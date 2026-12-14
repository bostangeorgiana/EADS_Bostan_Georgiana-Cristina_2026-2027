package com.example.requests;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class DeliveryRequestController {

    private final DeliveryRequestRepository repository;
    private int failures = 0;
    private long delayMs = 0;

    public DeliveryRequestController(DeliveryRequestRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/api/delivery-requests")
    public List<DeliveryRequest> findAll() {
        simulate("GET lista");
        return repository.findAll();
    }

    @GetMapping("/api/delivery-requests/{id}")
    public DeliveryRequest findById(@PathVariable Long id) {
        simulate("GET " + id);
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping("/api/delivery-requests")
    public DeliveryRequest create(@RequestBody DeliveryRequest request) {
        simulate("POST");
        request.id = null;
        request.status = "PENDING";
        return repository.save(request);
    }

    @PostMapping("/api/chaos")
    public String chaos(@RequestParam(defaultValue = "0") int failures,
                        @RequestParam(defaultValue = "0") long delayMs) {
        this.failures = failures;
        this.delayMs = delayMs;
        return "failures=" + failures + ", delayMs=" + delayMs;
    }

    private void simulate(String what) {
        System.out.println("[delivery-requests] cerere primita: " + what);
        if (delayMs > 0) {
            try {
                Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        if (failures > 0) {
            failures--;
            System.out.println("[delivery-requests] eroare simulata 503");
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Eroare simulata");
        }
    }
}
