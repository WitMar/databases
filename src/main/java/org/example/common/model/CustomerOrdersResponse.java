package org.example.common.model;

import java.util.List;

public record CustomerOrdersResponse(
        String database,
        CustomerPayload customer,
        List<OrderPayload> orders
) {
}

