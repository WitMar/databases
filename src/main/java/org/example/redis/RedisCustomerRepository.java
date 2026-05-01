package org.example.redis;

import org.springframework.data.repository.CrudRepository;

public interface RedisCustomerRepository extends CrudRepository<RedisCustomerHash, String> {
}

