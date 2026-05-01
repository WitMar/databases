package org.example.mysql;

import org.example.common.CustomerOrdersExample;
import org.example.common.DatabaseProfiles;
import org.example.common.model.CustomerOrdersRequest;
import org.example.common.model.CustomerOrdersResponse;
import org.example.common.model.CustomerPayload;
import org.example.common.support.CustomerOrdersNormalizer;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile(DatabaseProfiles.MYSQL)
public class MysqlExampleService implements CustomerOrdersExample {
    private static final String DATABASE = "mysql";

    private final MysqlCustomerRepository customerRepository;
    private final MysqlOrderRepository orderRepository;
    private final CustomerOrdersNormalizer normalizer;

    public MysqlExampleService(
            MysqlCustomerRepository customerRepository,
            MysqlOrderRepository orderRepository,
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
                .orElseThrow(() -> new IllegalArgumentException("MySQL customer not found: " + customerId));
        return normalizer.createResponse(DATABASE, customer, orderRepository.findByCustomerId(customerId));
    }
}

