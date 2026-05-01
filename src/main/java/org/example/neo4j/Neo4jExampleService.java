package org.example.neo4j;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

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
@Profile(DatabaseProfiles.NEO4J)
public class Neo4jExampleService implements CustomerOrdersExample {
    private static final String DATABASE = "neo4j";

    private final Neo4jCustomerRepository customerRepository;
    private final CustomerOrdersNormalizer normalizer;

    public Neo4jExampleService(Neo4jCustomerRepository customerRepository, CustomerOrdersNormalizer normalizer) {
        this.customerRepository = customerRepository;
        this.normalizer = normalizer;
    }

    @Override
    public String database() {
        return DATABASE;
    }

    @Override
    public CustomerOrdersResponse save(CustomerOrdersRequest request) {
        CustomerOrdersResponse normalized = normalizer.normalize(DATABASE, request);
        Neo4jCustomerNode node = new Neo4jCustomerNode(
                normalized.customer().id(),
                normalized.customer().name(),
                normalized.customer().email(),
                normalized.orders().stream()
                        .map(order -> new Neo4jOrderNode(
                                order.id(),
                                order.customerId(),
                                order.description(),
                                order.totalAmount(),
                                order.orderedAt()
                        ))
                        .toList()
        );
        customerRepository.save(node);
        return normalized;
    }

    @Override
    public CustomerOrdersResponse findByCustomerId(String customerId) {
        Neo4jCustomerNode customerNode = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Neo4j customer not found: " + customerId));
        CustomerPayload customer = new CustomerPayload(
                customerNode.getId(),
                customerNode.getName(),
                customerNode.getEmail()
        );
        List<OrderPayload> orders = Optional.ofNullable(customerNode.getOrders()).orElseGet(List::of).stream()
                .sorted(Comparator.comparing(Neo4jOrderNode::getOrderedAt))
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

