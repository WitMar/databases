package org.example.config;

import org.example.common.DatabaseProfiles;
import org.example.mongodb.MongoCustomerRepository;
import org.example.mongodb.MongoOrderRepository;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
@Profile(DatabaseProfiles.MONGODB)
@EnableMongoRepositories(basePackageClasses = {MongoCustomerRepository.class, MongoOrderRepository.class})
public class MongoRepositoriesConfiguration {
}

