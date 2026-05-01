package org.example.mongodb;

import java.util.List;

import org.example.common.CustomerOrdersExample;
import org.example.common.DatabaseProfiles;
import org.example.common.model.CustomerOrdersRequest;
import org.example.common.model.CustomerOrdersResponse;
import org.example.common.model.CustomerPayload;
import org.example.common.model.OrderPayload;
import org.example.common.support.CustomerOrdersNormalizer;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile(DatabaseProfiles.MONGODB)
public class MongoExampleService implements CustomerOrdersExample {
    private static final String DATABASE = "mongodb";

    private final MongoCustomerRepository customerRepository;
    private final MongoOrderRepository orderRepository;
    private final CustomerOrdersNormalizer normalizer;

    public MongoExampleService(
            MongoCustomerRepository customerRepository,
            MongoOrderRepository orderRepository,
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
        customerRepository.save(new MongoCustomerDocument(
                normalized.customer().id(),
                normalized.customer().name(),
                normalized.customer().email()
        ));
        orderRepository.saveAll(normalized.orders().stream()
                .map(order -> new MongoOrderDocument(
                        order.id(),
                        order.customerId(),
                        order.description(),
                        order.totalAmount(),
                        order.orderedAt()
                ))
                .toList());
        return normalized;
    }

    @Override
    public CustomerOrdersResponse findByCustomerId(String customerId) {
        MongoCustomerDocument customerDocument = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("MongoDB customer not found: " + customerId));
        CustomerPayload customer = new CustomerPayload(
                customerDocument.getId(),
                customerDocument.getName(),
                customerDocument.getEmail()
        );
        List<OrderPayload> orders = orderRepository.findByCustomerIdOrderByOrderedAt(customerId)
                .stream()
                .map(order -> new OrderPayload(
                        order.getId(),
                        order.getCustomerId(),
                        order.getDescription(),
                        order.getTotalAmount(),
                        order.getOrderedAt()
                ))
                .toList();
        return normalizer.createResponse(DATABASE, customer, orders);
    }
}

