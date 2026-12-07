package com.example.vros.optimization.internal;

import com.example.vros.common.ResourceNotFoundException;
import com.example.vros.delivery.DeliveryApi;
import com.example.vros.delivery.DeliveryApi.DeliveryInfo;
import com.example.vros.fleet.api.FleetApi;
import com.example.vros.fleet.api.FleetApi.VehicleInfo;
import com.example.vros.optimization.internal.OptimizationDto.DeliveryData;
import com.example.vros.optimization.internal.OptimizationDto.JobStatus;
import com.example.vros.optimization.internal.OptimizationDto.OptimizationRequest;
import com.example.vros.optimization.internal.OptimizationDto.OptimizationSolution;
import com.example.vros.optimization.internal.OptimizationDto.VehicleData;
import com.example.vros.scenario.ScenarioApi;
import com.example.vros.scenario.ScenarioApi.ScenarioInfo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OptimizationService {

    private final ScenarioApi scenarioApi;
    private final FleetApi fleetApi;
    private final DeliveryApi deliveryApi;
    private final OptimizationProducer producer;
    private final OptimizationJobStore jobStore;

    public OptimizationService(ScenarioApi scenarioApi, FleetApi fleetApi, DeliveryApi deliveryApi,
                               OptimizationProducer producer, OptimizationJobStore jobStore) {
        this.scenarioApi = scenarioApi;
        this.fleetApi = fleetApi;
        this.deliveryApi = deliveryApi;
        this.producer = producer;
        this.jobStore = jobStore;
    }

    public JobStatus submit(Long scenarioId) {
        ScenarioInfo scenario = scenarioApi.findScenario(scenarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Scenariul cu id " + scenarioId + " nu exista"));

        List<VehicleData> vehicles = new ArrayList<>();
        Double depotLatitude = null;
        Double depotLongitude = null;
        for (Long vehicleId : scenario.vehicleIds()) {
            Optional<VehicleInfo> found = fleetApi.findVehicle(vehicleId);
            if (found.isEmpty()) {
                continue;
            }
            VehicleInfo vehicle = found.get();
            vehicles.add(new VehicleData(vehicle.id(), vehicle.capacity()));
            if (depotLatitude == null && vehicle.depotLatitude() != null) {
                depotLatitude = vehicle.depotLatitude();
                depotLongitude = vehicle.depotLongitude();
            }
        }

        List<DeliveryData> deliveries = new ArrayList<>();
        for (Long deliveryId : scenario.deliveryIds()) {
            Optional<DeliveryInfo> found = deliveryApi.findDelivery(deliveryId);
            if (found.isEmpty()) {
                continue;
            }
            DeliveryInfo delivery = found.get();
            deliveries.add(new DeliveryData(delivery.id(), delivery.latitude(), delivery.longitude(),
                    delivery.quantity()));
        }

        String jobId = UUID.randomUUID().toString();
        JobStatus job = new JobStatus(jobId, scenarioId, "SUBMITTED", "Cererea a fost trimisa catre Worker");
        jobStore.saveStatus(job);
        producer.send(new OptimizationRequest(jobId, scenarioId, depotLatitude, depotLongitude, vehicles, deliveries));
        return job;
    }

    public JobStatus getStatus(String jobId) {
        JobStatus job = jobStore.getStatus(jobId);
        if (job == null) {
            throw new ResourceNotFoundException("Job-ul " + jobId + " nu exista");
        }
        return job;
    }

    public OptimizationSolution getSolution(String jobId) {
        getStatus(jobId);
        OptimizationSolution solution = jobStore.getSolution(jobId);
        if (solution == null) {
            throw new ResourceNotFoundException("Solutia pentru job-ul " + jobId + " nu este gata");
        }
        return solution;
    }
}