package com.example.vros.fleet.internal;

import com.example.vros.delivery.DeliveryCreated;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
public class DeliveryCreatedListener {

    private final VehicleRepository vehicleRepository;

    public DeliveryCreatedListener(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    @ApplicationModuleListener
    public void on(DeliveryCreated event) {
        int count = vehicleRepository.findAvailableWithMinCapacity(event.quantity()).size();
        if (count > 0) {
            System.out.println("FLEET: livrarea " + event.deliveryId() + " (" + event.quantity()
                    + " buc) poate fi dusa de " + count + " vehicule disponibile");
        } else {
            System.out.println("FLEET ATENTIE: niciun vehicul disponibil pentru livrarea " + event.deliveryId());
        }
    }
}