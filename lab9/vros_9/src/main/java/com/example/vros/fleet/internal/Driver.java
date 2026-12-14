package com.example.vros.fleet.internal;

import com.example.vros.common.Person;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "drivers")
public class Driver extends Person {

    @OneToOne(mappedBy = "driver")
    private Vehicle vehicle;

    @JsonIgnore
    @Column(name = "user_id")
    private Long userId;

    public Driver() {
    }

    public Driver(String name, String email, String phone) {
        super(name, email, phone);
    }

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    @Override
    public String toString() {
        return "Driver{id=" + getId() + ", name='" + getName() + "', email='" + getEmail() + "'}";
    }
}