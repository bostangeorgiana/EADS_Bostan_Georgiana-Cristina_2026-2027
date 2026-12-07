package com.example.vros.scenario.internal;

import com.example.vros.common.ResourceNotFoundException;
import com.example.vros.delivery.DeliveryApi;
import com.example.vros.fleet.api.FleetApi;
import com.example.vros.scenario.internal.ScenarioDto.ScenarioRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class ScenarioService {

    private final ScenarioRepository scenarioRepository;
    private final FleetApi fleetApi;
    private final DeliveryApi deliveryApi;

    public ScenarioService(ScenarioRepository scenarioRepository, FleetApi fleetApi, DeliveryApi deliveryApi) {
        this.scenarioRepository = scenarioRepository;
        this.fleetApi = fleetApi;
        this.deliveryApi = deliveryApi;
    }

    public List<Scenario> findAll() { return scenarioRepository.findAll(); }
    public Optional<Scenario> findById(Long id) { return scenarioRepository.findById(id); }
    public Scenario save(Scenario scenario) { return scenarioRepository.save(scenario); }
    public void deleteById(Long id) { scenarioRepository.deleteById(id); }

    public Optional<Scenario> findByName(String name) {
        return scenarioRepository.findByName(name);
    }

    @Transactional
    public Scenario create(ScenarioRequest request) {
        Scenario scenario = new Scenario();
        fill(scenario, request);
        return scenarioRepository.save(scenario);
    }

    @Transactional
    public Optional<Scenario> update(Long id, ScenarioRequest request) {
        Optional<Scenario> existing = scenarioRepository.findById(id);
        if (existing.isEmpty()) {
            return Optional.empty();
        }
        Scenario scenario = existing.get();
        fill(scenario, request);
        return Optional.of(scenarioRepository.save(scenario));
    }

    private void fill(Scenario scenario, ScenarioRequest request) {
        scenario.setName(request.name());

        Set<Long> vehicleIds = new HashSet<>();
        if (request.vehicleIds() != null) {
            for (Long vehicleId : request.vehicleIds()) {
                if (fleetApi.findVehicle(vehicleId).isEmpty()) {
                    throw new ResourceNotFoundException("Vehiculul cu id " + vehicleId + " nu exista");
                }
                vehicleIds.add(vehicleId);
            }
        }
        scenario.setVehicleIds(vehicleIds);

        Set<Long> deliveryIds = new HashSet<>();
        if (request.deliveryIds() != null) {
            for (Long deliveryId : request.deliveryIds()) {
                if (deliveryApi.findDelivery(deliveryId).isEmpty()) {
                    throw new ResourceNotFoundException("Livrarea cu id " + deliveryId + " nu exista");
                }
                deliveryIds.add(deliveryId);
            }
        }
        scenario.setDeliveryIds(deliveryIds);
    }
}