package org.example.common.model;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record CustomerOrdersRequest(
        @NotNull(message = "Customer details are required") @Valid CustomerPayload customer,
        @NotEmpty(message = "At least one order is required") List<@Valid OrderPayload> orders
) {
}

