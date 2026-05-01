package org.example.redis;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

public interface RedisOrderRepository extends CrudRepository<RedisOrderHash, String> {
    List<RedisOrderHash> findByCustomerId(String customerId);
}

