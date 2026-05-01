package org.example.mongodb;

import java.math.BigDecimal;
import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("orders")
public class MongoOrderDocument {
    @Id
    private String id;
    @Indexed
    private String customerId;
    private String description;
    private BigDecimal totalAmount;
    private Instant orderedAt;

    public MongoOrderDocument() {
    }

    public MongoOrderDocument(String id, String customerId, String description, BigDecimal totalAmount, Instant orderedAt) {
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

