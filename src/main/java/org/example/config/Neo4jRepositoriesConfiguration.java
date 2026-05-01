package org.example.config;

import org.example.common.DatabaseProfiles;
import org.example.neo4j.Neo4jCustomerRepository;
import org.example.neo4j.Neo4jOrderRepository;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.neo4j.repository.config.EnableNeo4jRepositories;

@Configuration
@Profile(DatabaseProfiles.NEO4J)
@EnableNeo4jRepositories(basePackageClasses = {Neo4jCustomerRepository.class, Neo4jOrderRepository.class})
public class Neo4jRepositoriesConfiguration {
}

