package org.example.common.support;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.example.common.model.CustomerOrdersRequest;
import org.example.common.model.CustomerOrdersResponse;
import org.example.common.model.CustomerPayload;
import org.example.common.model.OrderPayload;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomerOrdersNormalizerTest {

    @Test
    void normalizesMissingIdsAndCustomerReferences() {
        Clock fixedClock = Clock.fixed(Instant.parse("2026-05-01T12:00:00Z"), ZoneOffset.UTC);
        CustomerOrdersNormalizer normalizer = new CustomerOrdersNormalizer(fixedClock);

        CustomerOrdersRequest request = new CustomerOrdersRequest(
                new CustomerPayload(null, "Alice Johnson", "alice@example.com"),
                List.of(new OrderPayload(null, null, "Starter order", new BigDecimal("49.99"), null))
        );

        CustomerOrdersResponse normalized = normalizer.normalize("mysql", request);

        assertEquals("mysql", normalized.database());
        assertNotNull(normalized.customer().id());
        assertTrue(normalized.customer().id().startsWith("cust-"));
        assertEquals(normalized.customer().id(), normalized.orders().get(0).customerId());
        assertTrue(normalized.orders().get(0).id().startsWith("ord-"));
        assertEquals(Instant.parse("2026-05-01T12:00:00Z"), normalized.orders().get(0).orderedAt());
    }
}

