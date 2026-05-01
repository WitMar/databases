package org.example.neo4j;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;

@Node("Customer")
public class Neo4jCustomerNode {
    @Id
    private String id;
    private String name;
    private String email;
    @Relationship(type = "PLACED", direction = Relationship.Direction.OUTGOING)
    private List<Neo4jOrderNode> orders = new ArrayList<>();

    public Neo4jCustomerNode() {
    }

    public Neo4jCustomerNode(String id, String name, String email, List<Neo4jOrderNode> orders) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.orders = orders;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public List<Neo4jOrderNode> getOrders() {
        return orders;
    }
}

