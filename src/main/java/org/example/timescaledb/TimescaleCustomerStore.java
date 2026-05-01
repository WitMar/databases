package org.example.timescaledb;

import java.util.Optional;

import org.example.common.model.CustomerPayload;

public interface TimescaleCustomerStore {
    void save(CustomerPayload customer);

    Optional<CustomerPayload> findById(String customerId);
}

