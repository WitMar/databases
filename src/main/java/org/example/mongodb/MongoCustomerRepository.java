package org.example.mongodb;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface MongoCustomerRepository extends MongoRepository<MongoCustomerDocument, String> {
}

