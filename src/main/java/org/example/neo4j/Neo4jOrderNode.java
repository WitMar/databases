package org.example.neo4j;

import java.math.BigDecimal;
import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.neo4j.core.schema.Node;

@Node("Order")
public class Neo4jOrderNode {
    @Id
    private String id;
    private String customerId;
    private String description;
    private BigDecimal totalAmount;
    private Instant orderedAt;

    public Neo4jOrderNode() {
    }

    public Neo4jOrderNode(String id, String customerId, String description, BigDecimal totalAmount, Instant orderedAt) {
        this.id = id;
        this.customerId = customerId;
        this.description = description;
        this.totalAmount = totalAmount;
        this.orderedAt = orderedAt;
    }

    public String getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public Instant getOrderedAt() {
        return orderedAt;
    }
}

