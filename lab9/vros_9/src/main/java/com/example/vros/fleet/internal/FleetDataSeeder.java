package com.example.vros.fleet.internal;

import net.datafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

// DATAFAKER: depouri, soferi si vehicule de test, o singura data (daca nu exista depouri)
@Component
public class FleetDataSeeder implements CommandLineRunner {

    private final DepotRepository depotRepository;
    private final DriverRepository driverRepository;
    private final VehicleRepository vehicleRepository;

    public FleetDataSeeder(DepotRepository depotRepository, DriverRepository driverRepository,
                           VehicleRepository vehicleRepository) {
        this.depotRepository = depotRepository;
        this.driverRepository = driverRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @Override
    public void run(String... args) {
        if (depotRepository.count() > 0) {
            System.out.println("DataFaker (fleet): baza de date are deja date.");
            return;
        }

        Faker faker = new Faker();

        List<Depot> depots = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            depots.add(new Depot(
                    "Depot " + i + " " + faker.address().city(),
                    faker.number().randomDouble(4, 44, 48),
                    faker.number().randomDouble(4, 21, 29)));
        }
        depots = depotRepository.saveAll(depots);

        List<Driver> drivers = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            drivers.add(new Driver(
                    faker.name().fullName(),
                    "driver" + i + "." + faker.internet().emailAddress(),
                    faker.phoneNumber().cellPhone()));
        }
        drivers = driverRepository.saveAll(drivers);

        List<Vehicle> vehicles = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            Depot depot = depots.get(faker.number().numberBetween(0, depots.size()));
            Vehicle vehicle = new Vehicle("Vehicle " + i, faker.number().numberBetween(50, 501), depot);
            vehicle.setAvailable(faker.bool().bool());
            vehicle.setDriver(drivers.get(i - 1));
            vehicles.add(vehicle);
        }
        vehicleRepository.saveAll(vehicles);

        System.out.println("DataFaker (fleet): date generate");
    }
}