package org.example.common;

import java.util.List;

import org.example.common.model.CustomerOrdersRequest;
import org.example.common.model.CustomerOrdersResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ActiveCustomerOrdersExampleTest {

    @Test
    void failsWhenNoExampleIsActive() {
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> new ActiveCustomerOrdersExample(List.of())
        );

        assertEquals(
                "No active database example found. Set one Spring profile: mysql, mongodb, redis, neo4j, timescaledb, or qdrant.",
                exception.getMessage()
        );
    }

    @Test
    void returnsTheOnlyActiveExample() {
        CustomerOrdersExample example = new StubExample("redis");

        ActiveCustomerOrdersExample activeExample = assertDoesNotThrow(
                () -> new ActiveCustomerOrdersExample(List.of(example))
        );

        assertEquals(example, activeExample.delegate());
    }

    @Test
    void failsWhenMoreThanOneExampleIsActive() {
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> new ActiveCustomerOrdersExample(List.of(new StubExample("mysql"), new StubExample("mongodb")))
        );

        assertEquals(
                "More than one database example is active. Start the app with exactly one Spring profile.",
                exception.getMessage()
        );
    }

    private record StubExample(String database) implements CustomerOrdersExample {
        @Override
        public CustomerOrdersResponse save(CustomerOrdersRequest request) {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @Override
        public CustomerOrdersResponse findByCustomerId(String customerId) {
            throw new UnsupportedOperationException("Not needed for this test");
        }
    }
}

