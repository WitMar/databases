package org.example.common.support;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.example.common.ActiveCustomerOrdersExample;
import org.example.common.CustomerOrdersExample;
import org.example.common.model.CustomerOrdersRequest;
import org.example.common.model.CustomerOrdersResponse;
import org.example.common.model.CustomerPayload;
import org.example.common.model.GenerateDataResponse;
import org.example.common.model.OrderPayload;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GenerateDataServiceTest {

    @Test
    void generatesDefaultDatasetThroughTheActiveBackend() {
        RecordingExample example = new RecordingExample();
        GenerateDataService service = new GenerateDataService(
                new ActiveCustomerOrdersExample(List.of(example)),
                new SeededRandomCustomerOrdersFactory(
                        Clock.fixed(Instant.parse("2026-05-01T12:00:00Z"), ZoneOffset.UTC),
                        new Random(12345L)
                )
        );

        GenerateDataResponse response = service.generateDefaultData();

        assertEquals("redis", response.database());
        assertEquals(20, response.customersCreated());
        assertEquals(200, response.ordersCreated());
        assertEquals(20, response.customerIds().size());
        assertEquals(20, example.savedRequests().size());
        assertEquals(200, example.savedRequests().stream().mapToInt(request -> request.orders().size()).sum());
        assertTrue(example.savedRequests().stream().map(request -> request.orders().size()).distinct().count() > 1);
    }

    private static final class RecordingExample implements CustomerOrdersExample {
        private final List<CustomerOrdersRequest> savedRequests = new ArrayList<>();

        @Override
        public String database() {
            return "redis";
        }

        @Override
        public CustomerOrdersResponse save(CustomerOrdersRequest request) {
            savedRequests.add(request);
            String customerId = "cust-" + savedRequests.size();
            List<OrderPayload> orders = request.orders().stream()
                    .map(order -> new OrderPayload(
                            "ord-" + savedRequests.size() + "-" + (request.orders().indexOf(order) + 1),
                            customerId,
                            order.description(),
                            order.totalAmount(),
                            order.orderedAt()
                    ))
                    .toList();
            return new CustomerOrdersResponse(
                    database(),
                    new CustomerPayload(customerId, request.customer().name(), request.customer().email()),
                    orders
            );
        }

        @Override
        public CustomerOrdersResponse findByCustomerId(String customerId) {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        public List<CustomerOrdersRequest> savedRequests() {
            return savedRequests;
        }
    }

    private static final class SeededRandomCustomerOrdersFactory extends RandomCustomerOrdersFactory {
        private final Random random;

        private SeededRandomCustomerOrdersFactory(Clock clock, Random random) {
            super(clock);
            this.random = random;
        }

        @Override
        public List<CustomerOrdersRequest> createRequests(int customerCount, int orderCount) {
            return super.createRequests(customerCount, orderCount, random);
        }
    }
}

