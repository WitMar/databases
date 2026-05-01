package org.example.config;

import org.example.common.DatabaseProfiles;
import org.example.redis.RedisCustomerRepository;
import org.example.redis.RedisOrderRepository;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.repository.configuration.EnableRedisRepositories;

@Configuration
@Profile(DatabaseProfiles.REDIS)
@EnableRedisRepositories(basePackageClasses = {RedisCustomerRepository.class, RedisOrderRepository.class})
public class RedisRepositoriesConfiguration {
}

