package com.example.vros.scenario.internal;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "scenarios")
public class Scenario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "scenario_vehicles", joinColumns = @JoinColumn(name = "scenario_id"))
    @Column(name = "vehicle_id")
    private Set<Long> vehicleIds = new HashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "scenario_deliveries", joinColumns = @JoinColumn(name = "scenario_id"))
    @Column(name = "delivery_id")
    private Set<Long> deliveryIds = new HashSet<>();

    public Scenario() {
    }

    public Scenario(String name) {
        this.name = name;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Set<Long> getVehicleIds() { return vehicleIds; }
    public void setVehicleIds(Set<Long> vehicleIds) { this.vehicleIds = vehicleIds; }

    public Set<Long> getDeliveryIds() { return deliveryIds; }
    public void setDeliveryIds(Set<Long> deliveryIds) { this.deliveryIds = deliveryIds; }

    @Override
    public String toString() {
        return "Scenario{id=" + id + ", name='" + name + "'}";
    }
}