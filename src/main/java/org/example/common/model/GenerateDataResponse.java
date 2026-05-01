package org.example.common.model;

import java.util.List;

public record GenerateDataResponse(
        String database,
        int customersCreated,
        int ordersCreated,
        List<String> customerIds
) {
}

