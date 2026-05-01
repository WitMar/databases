package org.example.timescaledb;

import org.example.common.CustomerOrdersExample;
import org.example.common.DatabaseProfiles;
import org.example.common.model.CustomerOrdersRequest;
import org.example.common.model.CustomerOrdersResponse;
import org.example.common.model.CustomerPayload;
import org.example.common.support.CustomerOrdersNormalizer;
import org.example.timescaledb.TimescaleCustomerStore;
import org.example.timescaledb.TimescaleOrderRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile(DatabaseProfiles.TIMESCALEDB)
public class TimescaleExampleService implements CustomerOrdersExample {
    private static final String DATABASE = "timescaledb";

    private final TimescaleCustomerStore customerRepository;
    private final TimescaleOrderRepository orderRepository;
    private final CustomerOrdersNormalizer normalizer;

    public TimescaleExampleService(
            TimescaleCustomerStore customerRepository,
            TimescaleOrderRepository orderRepository,
            CustomerOrdersNormalizer normalizer
    ) {
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
        this.normalizer = normalizer;
    }

    @Override
    public String database() {
        return DATABASE;
    }

    @Override
    public CustomerOrdersResponse save(CustomerOrdersRequest request) {
        CustomerOrdersResponse normalized = normalizer.normalize(DATABASE, request);
        customerRepository.save(normalized.customer());
        orderRepository.saveAll(normalized.orders());
        return normalized;
    }

    @Override
    public CustomerOrdersResponse findByCustomerId(String customerId) {
        CustomerPayload customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("TimescaleDB customer not found: " + customerId));
        return normalizer.createResponse(DATABASE, customer, orderRepository.findByCustomerId(customerId));
    }
}

