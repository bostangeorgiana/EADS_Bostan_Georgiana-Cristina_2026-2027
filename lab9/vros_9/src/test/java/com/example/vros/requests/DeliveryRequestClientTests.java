package com.example.vros.requests;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.vros.requests.internal.DeliveryRequestClient;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestClientException;

@ApplicationModuleTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DeliveryRequestClientTests {

    static final AtomicInteger hits = new AtomicInteger();
    static volatile int failuresLeft = 0;
    static volatile boolean slow = false;
    static HttpServer server;

    static {
        try {
            server = HttpServer.create(new InetSocketAddress(0), 0);
            server.setExecutor(Executors.newCachedThreadPool());
            server.createContext("/api/delivery-requests", exchange -> {
                hits.incrementAndGet();
                if (slow) {
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException ignored) {
                    }
                }
                if (failuresLeft > 0) {
                    failuresLeft--;
                    exchange.sendResponseHeaders(503, -1);
                    exchange.close();
                    return;
                }
                byte[] body = "[{\"id\":1,\"customerName\":\"Ana\",\"address\":\"Iasi\",\"latitude\":47.1,\"longitude\":27.6,\"quantity\":5,\"status\":\"PENDING\"}]".getBytes();
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, body.length);
                exchange.getResponseBody().write(body);
                exchange.close();
            });
            server.start();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("delivery-requests.url", () -> "http://localhost:" + server.getAddress().getPort());
        registry.add("delivery-requests.read-timeout-ms", () -> "500");
        registry.add("resilience4j.retry.instances.deliveryRequests.wait-duration", () -> "100ms");
    }

    @Autowired
    DeliveryRequestClient client;

    @BeforeEach
    void reset() {
        hits.set(0);
        failuresLeft = 0;
        slow = false;
    }

    @Test
    @Order(1)
    void retryRecoversFromTemporaryFailures() {
        failuresLeft = 2;
        DeliveryRequestClient.Result result = client.findAll();
        assertThat(result.source()).isEqualTo("remote");
        assertThat(hits.get()).isEqualTo(3);
    }

    @Test
    @Order(2)
    void postIsNotRetried() {
        failuresLeft = 5;
        DeliveryRequestClient.Item item = new DeliveryRequestClient.Item(null, "Ana", "Iasi", 47.1, 27.6, 5, null);
        assertThatThrownBy(() -> client.create(item)).isInstanceOf(RestClientException.class);
        assertThat(hits.get()).isEqualTo(1);
    }

    @Test
    @Order(3)
    void timeoutStopsWaitingAndFallbackIsUsed() {
        slow = true;
        long start = System.currentTimeMillis();
        DeliveryRequestClient.Result result = client.findAll();
        long elapsed = System.currentTimeMillis() - start;
        assertThat(result.source()).isEqualTo("fallback-cache");
        assertThat(result.items()).isNotEmpty();
        assertThat(hits.get()).isEqualTo(3);
        assertThat(elapsed).isLessThan(4000);
    }

    @Test
    @Order(4)
    void unavailableServiceUsesFallback() {
        server.stop(0);
        DeliveryRequestClient.Result result = client.findAll();
        assertThat(result.source()).isEqualTo("fallback-cache");
        assertThat(result.items()).isNotEmpty();
    }
}