package org.example.mongodb;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("customers")
public class MongoCustomerDocument {
    @Id
    private String id;
    private String name;
    private String email;

    public MongoCustomerDocument() {
    }

    public MongoCustomerDocument(String id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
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
}

