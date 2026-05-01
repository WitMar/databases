package org.example.qdrant;

import java.math.BigDecimal;
import java.time.Instant;

public record QdrantOrderRecord(
        String id,
        String customerId,
        String description,
        BigDecimal totalAmount,
        Instant orderedAt
) {
}


