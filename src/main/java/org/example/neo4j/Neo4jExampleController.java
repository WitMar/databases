package org.example.neo4j;

import org.example.common.DatabaseProfiles;
import org.example.common.model.CustomerOrdersRequest;
import org.example.common.model.CustomerOrdersResponse;
import org.springframework.context.annotation.Profile;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/examples/neo4j")
@Profile(DatabaseProfiles.NEO4J)
@Validated
public class Neo4jExampleController {
    private final Neo4jExampleService service;

    public Neo4jExampleController(Neo4jExampleService service) {
        this.service = service;
    }

    @PostMapping("/customers-orders")
    public CustomerOrdersResponse save(@Valid @RequestBody CustomerOrdersRequest request) {
        return service.save(request);
    }

    @GetMapping("/customers/{customerId}")
    public CustomerOrdersResponse findByCustomerId(@PathVariable String customerId) {
        return service.findByCustomerId(customerId);
    }
}

