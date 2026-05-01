package org.example.common.support;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.example.common.model.CustomerOrdersRequest;
import org.example.common.model.CustomerOrdersResponse;
import org.example.common.model.CustomerPayload;
import org.example.common.model.OrderPayload;
import org.springframework.stereotype.Component;

@Component
public class CustomerOrdersNormalizer {
    private final Clock clock;

    public CustomerOrdersNormalizer(Clock clock) {
        this.clock = clock;
    }

    public CustomerOrdersResponse normalize(String database, CustomerOrdersRequest request) {
        String customerId = hasText(request.customer().id()) ? request.customer().id() : generateId("cust");
        CustomerPayload customer = new CustomerPayload(customerId, request.customer().name(), request.customer().email());
        List<OrderPayload> orders = request.orders().stream()
                .map(order -> new OrderPayload(
                        hasText(order.id()) ? order.id() : generateId("ord"),
                        customerId,
                        order.description(),
                        order.totalAmount(),
                        order.orderedAt() != null ? order.orderedAt() : Instant.now(clock)
                ))
                .toList();
        return new CustomerOrdersResponse(database, customer, orders);
    }

    public CustomerOrdersResponse createResponse(String database, CustomerPayload customer, List<OrderPayload> orders) {
        return new CustomerOrdersResponse(database, customer, List.copyOf(orders));
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String generateId(String prefix) {
        return prefix + "-" + UUID.randomUUID();
    }
}

