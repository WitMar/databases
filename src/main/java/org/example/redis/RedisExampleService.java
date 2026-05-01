package org.example.redis;

import java.util.Comparator;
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
@Profile(DatabaseProfiles.REDIS)
public class RedisExampleService implements CustomerOrdersExample {
    private static final String DATABASE = "redis";

    private final RedisCustomerRepository customerRepository;
    private final RedisOrderRepository orderRepository;
    private final CustomerOrdersNormalizer normalizer;

    public RedisExampleService(
            RedisCustomerRepository customerRepository,
            RedisOrderRepository orderRepository,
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
        customerRepository.save(new RedisCustomerHash(
                normalized.customer().id(),
                normalized.customer().name(),
                normalized.customer().email()
        ));
        orderRepository.saveAll(normalized.orders().stream()
                .map(order -> new RedisOrderHash(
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
        RedisCustomerHash customerHash = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Redis customer not found: " + customerId));
        CustomerPayload customer = new CustomerPayload(
                customerHash.getId(),
                customerHash.getName(),
                customerHash.getEmail()
        );
        List<OrderPayload> orders = orderRepository.findByCustomerId(customerId)
                .stream()
                .sorted(Comparator.comparing(RedisOrderHash::getOrderedAt))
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

