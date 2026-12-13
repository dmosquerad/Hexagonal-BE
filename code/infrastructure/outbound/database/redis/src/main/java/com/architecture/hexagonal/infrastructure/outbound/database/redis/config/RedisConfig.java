package com.architecture.hexagonal.infrastructure.outbound.database.redis.config;

import com.architecture.hexagonal.infrastructure.outbound.database.redis.naming.RedisLockNames;
import net.javacrumbs.shedlock.core.DefaultLockingTaskExecutor;
import net.javacrumbs.shedlock.core.LockProvider;
import net.javacrumbs.shedlock.core.LockingTaskExecutor;
import net.javacrumbs.shedlock.provider.redis.spring.RedisLockProvider;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.cache.autoconfigure.RedisCacheManagerBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Role;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

@Configuration
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
public class RedisConfig {

  @Bean
  @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
  public LockProvider redisLockProvider(final RedisConnectionFactory connectionFactory) {
    return new RedisLockProvider(connectionFactory, RedisLockNames.NAMESPACE);
  }

  @Bean
  @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
  public LockingTaskExecutor lockingTaskExecutor(final LockProvider lockProvider) {
    return new DefaultLockingTaskExecutor(lockProvider);
  }

  @Bean
  public RedisCacheManagerBuilderCustomizer redisCacheManagerBuilderCustomizer(
      final RedisConnectionFactory connectionFactory) {
    return builder ->
        builder.cacheWriter(
            RedisCacheWriter.create(
                connectionFactory, RedisCacheWriter.RedisCacheWriterConfigurer::immediateWrites));
  }

  @Bean
  @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
  public RedisTemplate<String, Object> idempotencyResultRedisTemplate(
      final RedisConnectionFactory connectionFactory) {
    final RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
    redisTemplate.setConnectionFactory(connectionFactory);
    redisTemplate.setKeySerializer(new StringRedisSerializer());
    redisTemplate.setValueSerializer(
        GenericJacksonJsonRedisSerializer.builder()
            .enableDefaultTyping(
                BasicPolymorphicTypeValidator.builder()
                    .allowIfSubType("com.architecture.hexagonal.")
                    .build())
            .customize(builder -> builder.findAndAddModules())
            .build());
    return redisTemplate;
  }
}
