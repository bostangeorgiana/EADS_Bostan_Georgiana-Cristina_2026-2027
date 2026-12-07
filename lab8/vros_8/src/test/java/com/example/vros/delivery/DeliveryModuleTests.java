package com.example.vros.delivery;

import com.example.vros.delivery.internal.DeliveryDto.DeliveryRequest;
import com.example.vros.delivery.internal.DeliveryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.PublishedEvents;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@ApplicationModuleTest
@Transactional
class DeliveryModuleTests {

    @Autowired
    DeliveryApi deliveryApi;

    @Autowired
    DeliveryService deliveryService;

    @Test
    void createDeliveryPublishesDeliveryCreatedEvent(PublishedEvents events) {
        Long customerId = deliveryApi.createCustomer("Client Test", "test" + System.nanoTime() + "@vros.ro",
                "0700000000", "Iasi", 47.16, 27.58, null);

        deliveryService.create(new DeliveryRequest(customerId, 5, "test modul"));

        assertThat(events.ofType(DeliveryCreated.class)
                .matching(event -> event.customerId().equals(customerId))).hasSize(1);
    }
}