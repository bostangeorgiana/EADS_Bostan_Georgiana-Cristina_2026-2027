package com.example.vros.fleet;

import com.example.vros.fleet.internal.Driver;
import com.example.vros.fleet.internal.DriverRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DriverApi {

    private final DriverRepository driverRepository;

    public DriverApi(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    @Transactional
    public Long createDriver(String name, String email, String phone, Long userId) {
        Driver driver = new Driver(name, email, phone);
        driver.setUserId(userId);
        return driverRepository.save(driver).getId();
    }
}