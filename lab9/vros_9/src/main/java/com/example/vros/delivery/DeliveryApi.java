package com.example.vros.delivery;

import com.example.vros.delivery.internal.Customer;
import com.example.vros.delivery.internal.CustomerRepository;
import com.example.vros.delivery.internal.Delivery;
import com.example.vros.delivery.internal.DeliveryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class DeliveryApi {

    public record DeliveryInfo(Long id, double latitude, double longitude, int quantity) {
    }

    private final DeliveryRepository deliveryRepository;
    private final CustomerRepository customerRepository;

    public DeliveryApi(DeliveryRepository deliveryRepository, CustomerRepository customerRepository) {
        this.deliveryRepository = deliveryRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public Optional<DeliveryInfo> findDelivery(Long id) {
        Optional<Delivery> found = deliveryRepository.findById(id);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        Delivery delivery = found.get();
        return Optional.of(new DeliveryInfo(delivery.getId(), delivery.getCustomer().getLatitude(),
                delivery.getCustomer().getLongitude(), delivery.getQuantity()));
    }

    @Transactional
    public Long createCustomer(String name, String email, String phone, String address,
                               Double latitude, Double longitude, Long userId) {
        Customer customer = new Customer(name, email, phone, address, latitude, longitude);
        customer.setUserId(userId);
        return customerRepository.save(customer).getId();
    }
}