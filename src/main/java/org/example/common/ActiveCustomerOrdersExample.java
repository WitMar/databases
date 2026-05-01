package org.example.common;

import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class ActiveCustomerOrdersExample {
    private final CustomerOrdersExample delegate;

    public ActiveCustomerOrdersExample(List<CustomerOrdersExample> examples) {
        if (examples.isEmpty()) {
            throw new IllegalStateException("No active database example found. Set one Spring profile: mysql, mongodb, redis, neo4j, timescaledb, or qdrant.");
        }
        if (examples.size() > 1) {
            throw new IllegalStateException("More than one database example is active. Start the app with exactly one Spring profile.");
        }
        this.delegate = examples.get(0);
    }

    public CustomerOrdersExample delegate() {
        return delegate;
    }
}

