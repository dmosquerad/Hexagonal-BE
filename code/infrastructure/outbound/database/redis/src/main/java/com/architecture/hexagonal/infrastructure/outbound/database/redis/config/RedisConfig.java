package com.architecture.hexagonal.infrastructure.outbound.database.redis.config;

import com.architecture.hexagonal.infrastructure.outbound.database.redis.naming.RedisLockNames;
import net.javacrumbs.shedlock.core.DefaultLockingTaskExecutor;
import net.javacrumbs.shedlock.core.LockProvider;
import net.javacrumbs.shedlock.core.LockingTaskExecutor;
import net.javacrumbs.shedlock.provider.redis.spring.RedisLockProvider;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;

@Configuration
@EnableCaching
public class RedisConfig {

  @Bean
  public LockProvider redisLockProvider(final RedisConnectionFactory connectionFactory) {
    return new RedisLockProvider(connectionFactory, RedisLockNames.NAMESPACE);
  }

  @Bean
  public LockingTaskExecutor lockingTaskExecutor(final LockProvider lockProvider) {
    return new DefaultLockingTaskExecutor(lockProvider);
  }
}
