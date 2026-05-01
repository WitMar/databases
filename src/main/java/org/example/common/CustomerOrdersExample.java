package org.example.common;

import org.example.common.model.CustomerOrdersRequest;
import org.example.common.model.CustomerOrdersResponse;

public interface CustomerOrdersExample {
    String database();

    CustomerOrdersResponse save(CustomerOrdersRequest request);

    CustomerOrdersResponse findByCustomerId(String customerId);
}

