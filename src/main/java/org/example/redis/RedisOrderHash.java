package org.example.redis;

import java.math.BigDecimal;
import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

@RedisHash("orders")
public class RedisOrderHash {
    @Id
    private String id;
    @Indexed
    private String customerId;
    private String description;
    private BigDecimal totalAmount;
    private Instant orderedAt;

    public RedisOrderHash() {
    }

    public RedisOrderHash(String id, String customerId, String description, BigDecimal totalAmount, Instant orderedAt) {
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

