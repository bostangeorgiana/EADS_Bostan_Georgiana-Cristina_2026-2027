package com.example.vros.requests.internal;

import io.github.resilience4j.retry.annotation.Retry;
import java.time.Duration;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class DeliveryRequestClient {

    public record Item(Long id, String customerName, String address,
                       Double latitude, Double longitude, Integer quantity, String status) {
    }

    public record Result(String source, List<Item> items) {
    }

    private final RestClient restClient;
    private volatile List<Item> lastKnown = List.of();

    public DeliveryRequestClient(@Value("${delivery-requests.url}") String url,
                                 @Value("${delivery-requests.connect-timeout-ms}") int connectTimeoutMs,
                                 @Value("${delivery-requests.read-timeout-ms}") int readTimeoutMs) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        factory.setReadTimeout(Duration.ofMillis(readTimeoutMs));
        this.restClient = RestClient.builder().baseUrl(url).requestFactory(factory).build();
    }

    @Retry(name = "deliveryRequests", fallbackMethod = "findAllFallback")
    public Result findAll() {
        System.out.println("[requests] incercare GET /api/delivery-requests");
        List<Item> items = restClient.get()
                .uri("/api/delivery-requests")
                .retrieve()
                .body(new ParameterizedTypeReference<List<Item>>() {});
        lastKnown = items;
        return new Result("remote", items);
    }

    public Result findAllFallback(Throwable t) {
        System.out.println("[requests] FALLBACK: " + t.getMessage());
        return new Result("fallback-cache", lastKnown);
    }

    public Item create(Item item) {
        System.out.println("[requests] POST /api/delivery-requests (fara retry)");
        return restClient.post()
                .uri("/api/delivery-requests")
                .body(item)
                .retrieve()
                .body(Item.class);
    }
}