package com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config;

import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.ComponentScan;

@EnableAutoConfiguration
@EnableCaching
@ComponentScan(
    basePackages = {
      "com.architecture.hexagonal.infrastructure.outbound.database.redis.config",
      "com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper"
    })
public class RedisTestApplication {
}
