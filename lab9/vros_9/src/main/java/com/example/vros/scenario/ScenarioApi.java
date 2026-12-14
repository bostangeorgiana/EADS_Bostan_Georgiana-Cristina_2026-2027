package com.example.vros.scenario;

import com.example.vros.scenario.internal.Scenario;
import com.example.vros.scenario.internal.ScenarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
public class ScenarioApi {

    public record ScenarioInfo(Long id, String name, Set<Long> vehicleIds, Set<Long> deliveryIds) {
    }

    private final ScenarioRepository scenarioRepository;

    public ScenarioApi(ScenarioRepository scenarioRepository) {
        this.scenarioRepository = scenarioRepository;
    }

    @Transactional(readOnly = true)
    public Optional<ScenarioInfo> findScenario(Long id) {
        Optional<Scenario> found = scenarioRepository.findById(id);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        Scenario scenario = found.get();
        return Optional.of(new ScenarioInfo(scenario.getId(), scenario.getName(),
                new HashSet<>(scenario.getVehicleIds()), new HashSet<>(scenario.getDeliveryIds())));
    }
}