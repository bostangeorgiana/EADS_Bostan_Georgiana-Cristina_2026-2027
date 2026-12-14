package com.example.worker;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class DistanceClient {

    private final RestClient restClient;

    public DistanceClient(@Value("${distance.url}") String url) {
        this.restClient = RestClient.create(url);
    }

    public double distance(double lat1, double lon1, double lat2, double lon2) {
        String body = restClient.get()
                .uri("/api/distance?lat1={a}&lon1={b}&lat2={c}&lon2={d}", lat1, lon1, lat2, lon2)
                .retrieve()
                .body(String.class);
        return Double.parseDouble(body);
    }
}