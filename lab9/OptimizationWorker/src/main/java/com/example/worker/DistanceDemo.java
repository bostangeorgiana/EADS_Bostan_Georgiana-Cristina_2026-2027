package com.example.worker;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
public class DistanceDemo {

    private final DistanceClient client;

    public DistanceDemo(DistanceClient client) {
        this.client = client;
    }

    @Scheduled(fixedDelay = 10000)
    public void callDistanceService() {
        try {
            double km = client.distance(47.1585, 27.6014, 44.4268, 26.1025);
            System.out.println("[distance] Iasi -> Bucuresti = " + Math.round(km) + " km");
        } catch (Exception e) {
            System.out.println("[distance] Serviciul nu raspunde: " + e.getMessage());
        }
    }
}