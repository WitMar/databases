package org.example.redis;

import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

@RedisHash("customers")
public class RedisCustomerHash {
    @Id
    private String id;
    private String name;
    private String email;

    public RedisCustomerHash() {
    }

    public RedisCustomerHash(String id, String name, String email) {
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

