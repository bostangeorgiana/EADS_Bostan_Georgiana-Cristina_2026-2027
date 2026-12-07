package com.example.vros.delivery.internal;

import net.datafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

// DATAFAKER: clienti si livrari de test, o singura data (daca nu exista livrari)
@Component
public class DeliveryDataSeeder implements CommandLineRunner {

    private final CustomerRepository customerRepository;
    private final DeliveryRepository deliveryRepository;

    public DeliveryDataSeeder(CustomerRepository customerRepository, DeliveryRepository deliveryRepository) {
        this.customerRepository = customerRepository;
        this.deliveryRepository = deliveryRepository;
    }

    @Override
    public void run(String... args) {
        if (deliveryRepository.count() > 0) {
            System.out.println("DataFaker (delivery): baza de date are deja date.");
            return;
        }

        Faker faker = new Faker();

        List<Customer> customers = new ArrayList<>();
        for (int i = 1; i <= 1000; i++) {
            customers.add(new Customer(
                    faker.name().fullName(),
                    "customer" + i + "." + faker.internet().emailAddress(),
                    faker.phoneNumber().cellPhone(),
                    faker.address().fullAddress(),
                    faker.number().randomDouble(4, 44, 48),
                    faker.number().randomDouble(4, 21, 29)));
        }
        customers = customerRepository.saveAll(customers);

        List<Delivery> deliveries = new ArrayList<>();
        for (int i = 1; i <= 10000; i++) {
            Customer customer = customers.get(faker.number().numberBetween(0, customers.size()));
            Delivery delivery = new Delivery(customer, faker.number().numberBetween(1, 101), faker.lorem().sentence());
            delivery.setCreatedAt(LocalDateTime.ofInstant(
                    faker.timeAndDate().past(60, TimeUnit.DAYS), ZoneId.systemDefault()));
            deliveries.add(delivery);
        }
        deliveryRepository.saveAll(deliveries);

        System.out.println("DataFaker (delivery): date generate");
    }
}