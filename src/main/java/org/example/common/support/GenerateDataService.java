package org.example.common.support;

import java.util.List;

import org.example.common.ActiveCustomerOrdersExample;
import org.example.common.CustomerOrdersExample;
import org.example.common.model.CustomerOrdersResponse;
import org.example.common.model.GenerateDataResponse;
import org.springframework.stereotype.Service;

@Service
public class GenerateDataService {
    private static final int DEFAULT_CUSTOMER_COUNT = 20;
    private static final int DEFAULT_ORDER_COUNT = 200;

    private final CustomerOrdersExample example;
    private final RandomCustomerOrdersFactory randomCustomerOrdersFactory;

    public GenerateDataService(
            ActiveCustomerOrdersExample activeExample,
            RandomCustomerOrdersFactory randomCustomerOrdersFactory
    ) {
        this.example = activeExample.delegate();
        this.randomCustomerOrdersFactory = randomCustomerOrdersFactory;
    }

    public GenerateDataResponse generateDefaultData() {
        List<CustomerOrdersResponse> responses = randomCustomerOrdersFactory.createRequests(
                        DEFAULT_CUSTOMER_COUNT,
                        DEFAULT_ORDER_COUNT
                ).stream()
                .map(example::save)
                .toList();

        int ordersCreated = responses.stream()
                .mapToInt(response -> response.orders().size())
                .sum();

        List<String> customerIds = responses.stream()
                .map(response -> response.customer().id())
                .toList();

        return new GenerateDataResponse(
                example.database(),
                responses.size(),
                ordersCreated,
                customerIds
        );
    }
}

