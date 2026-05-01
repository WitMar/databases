package org.example.neo4j;

import org.springframework.data.neo4j.repository.Neo4jRepository;

public interface Neo4jOrderRepository extends Neo4jRepository<Neo4jOrderNode, String> {
}

