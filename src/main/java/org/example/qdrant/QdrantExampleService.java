package org.example.qdrant;

import org.example.common.CustomerOrdersExample;
import org.example.common.model.CustomerOrdersRequest;
import org.example.common.model.CustomerOrdersResponse;
import org.example.common.model.CustomerPayload;
import org.example.common.support.CustomerOrdersNormalizer;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("qdrant")
public class QdrantExampleService implements CustomerOrdersExample {
    private static final String DATABASE = "qdrant";

    private final QdrantCustomerRepository customerRepository;
    private final QdrantOrderRepository orderRepository;
    private final CustomerOrdersNormalizer normalizer;

    public QdrantExampleService(
            QdrantCustomerRepository customerRepository,
            QdrantOrderRepository orderRepository,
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
                .orElseThrow(() -> new IllegalArgumentException("Qdrant customer not found: " + customerId));
        return normalizer.createResponse(DATABASE, customer, orderRepository.findByCustomerId(customerId));
    }
}


