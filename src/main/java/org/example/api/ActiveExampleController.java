package org.example.api;

import org.example.common.ActiveCustomerOrdersExample;
import org.example.common.CustomerOrdersExample;
import org.example.common.model.CustomerOrdersRequest;
import org.example.common.model.CustomerOrdersResponse;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/examples/active")
@Validated
public class ActiveExampleController {
    private final CustomerOrdersExample example;

    public ActiveExampleController(ActiveCustomerOrdersExample activeExample) {
        this.example = activeExample.delegate();
    }

    @GetMapping
    public java.util.Map<String, Object> index() {
        return java.util.Map.of(
                "database", example.database(),
                "endpoints", java.util.List.of(
                        "/api/generateData",
                        "/api/examples/active/customers-orders",
                        "/api/examples/active/customers/{customerId}"
                )
        );
    }

    @PostMapping("/customers-orders")
    public CustomerOrdersResponse save(@Valid @RequestBody CustomerOrdersRequest request) {
        return example.save(request);
    }

    @GetMapping("/customers/{customerId}")
    public CustomerOrdersResponse findByCustomerId(@PathVariable String customerId) {
        return example.findByCustomerId(customerId);
    }
}

