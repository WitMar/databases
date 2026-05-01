package org.example.common.support;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Random;

import org.example.common.model.CustomerOrdersRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RandomCustomerOrdersFactoryTest {

    @Test
    void createsTwentyCustomersAndTwoHundredOrders() {
        RandomCustomerOrdersFactory factory = new RandomCustomerOrdersFactory(
                Clock.fixed(Instant.parse("2026-05-01T12:00:00Z"), ZoneOffset.UTC)
        );

        List<CustomerOrdersRequest> requests = factory.createRequests(20, 200, new Random(12345L));
        List<Integer> orderCounts = requests.stream()
                .map(request -> request.orders().size())
                .toList();

        assertEquals(20, requests.size());
        assertEquals(200, orderCounts.stream().mapToInt(Integer::intValue).sum());
        assertTrue(requests.stream().allMatch(request -> request.customer().name() != null && !request.customer().name().isBlank()));
        assertTrue(requests.stream().allMatch(request -> request.customer().email().endsWith("@example.com")));
        assertTrue(orderCounts.stream().allMatch(count -> count >= 1));
        assertTrue(orderCounts.stream().distinct().count() > 1);
        assertTrue(requests.stream().flatMap(request -> request.orders().stream()).allMatch(order -> order.totalAmount().signum() >= 0));
    }

    @Test
    void rejectsInvalidCounts() {
        RandomCustomerOrdersFactory factory = new RandomCustomerOrdersFactory(Clock.systemUTC());

        assertThrows(IllegalArgumentException.class, () -> factory.createRequests(0, 200));
        assertThrows(IllegalArgumentException.class, () -> factory.createRequests(20, 19));
    }
}

