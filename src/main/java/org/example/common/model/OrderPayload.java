package org.example.common.model;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record OrderPayload(
        String id,
        String customerId,
        @NotBlank(message = "Order description is required") String description,
        @NotNull(message = "Order totalAmount is required") @DecimalMin(value = "0.0", inclusive = true, message = "Order totalAmount must be zero or greater") BigDecimal totalAmount,
        Instant orderedAt
) {
}

