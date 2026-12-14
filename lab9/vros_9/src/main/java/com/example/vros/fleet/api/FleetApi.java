package com.example.vros.fleet.api;

import com.example.vros.fleet.internal.Vehicle;
import com.example.vros.fleet.internal.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class FleetApi {

    public record VehicleInfo(Long id, int capacity, Double depotLatitude, Double depotLongitude) {
    }

    private final VehicleRepository vehicleRepository;

    public FleetApi(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    @Transactional(readOnly = true)
    public Optional<VehicleInfo> findVehicle(Long id) {
        Optional<Vehicle> found = vehicleRepository.findById(id);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        Vehicle vehicle = found.get();
        Double depotLatitude = null;
        Double depotLongitude = null;
        if (vehicle.getDepot() != null) {
            depotLatitude = vehicle.getDepot().getLatitude();
            depotLongitude = vehicle.getDepot().getLongitude();
        }
        return Optional.of(new VehicleInfo(vehicle.getId(), vehicle.getCapacity(), depotLatitude, depotLongitude));
    }
}