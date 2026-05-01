package org.example.api;

import java.util.List;
import java.util.Map;

import org.example.common.ActiveCustomerOrdersExample;
import org.example.common.CustomerOrdersExample;
import org.example.common.model.GenerateDataResponse;
import org.example.common.support.GenerateDataService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ApiIndexController {
    private final CustomerOrdersExample example;
    private final GenerateDataService generateDataService;

    public ApiIndexController(ActiveCustomerOrdersExample activeExample, GenerateDataService generateDataService) {
        this.example = activeExample.delegate();
        this.generateDataService = generateDataService;
    }

    @GetMapping
    public Map<String, Object> index() {
        return Map.of(
                "message", "Customer and order examples across MySQL, MongoDB, Redis, Neo4j, TimescaleDB, and Qdrant",
                "activeDatabase", example.database(),
                "runWithProfile", "--spring.profiles.active=" + example.database(),
                "generateDataEndpoint", "/api/generateData",
                "exampleEndpoints", List.of(
                        "/api/generateData",
                        "/api/examples/active/customers-orders",
                        "/api/examples/active/customers/{customerId}",
                        "/api/examples/" + example.database() + "/customers-orders",
                        "/api/examples/" + example.database() + "/customers/{customerId}"
                )
        );
    }

    @GetMapping("/generateData")
    public GenerateDataResponse generateData() {
        return generateDataService.generateDefaultData();
    }
}

