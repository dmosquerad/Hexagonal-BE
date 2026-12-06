package com.architecture.hexagonal.infrastructure.outbound.database.redis.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import net.javacrumbs.shedlock.core.DefaultLockingTaskExecutor;
import net.javacrumbs.shedlock.core.LockConfiguration;
import net.javacrumbs.shedlock.core.LockProvider;
import net.javacrumbs.shedlock.core.LockingTaskExecutor;
import net.javacrumbs.shedlock.provider.redis.spring.RedisLockProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.cache.interceptor.CacheInterceptor;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.RedisConnectionFactory;

@ExtendWith(MockitoExtension.class)
class RedisConfigTest {

  @Mock private RedisConnectionFactory connectionFactory;
  @Mock private LockProvider lockProvider;
  private RedisConfig redisConfig;

  @BeforeEach
  void setUp() {
    redisConfig = new RedisConfig();
  }

  @Test
  void shouldEnableSpringCaching() {
    try (final var context = new AnnotationConfigApplicationContext()) {
      context.register(RedisConfig.class, TestCacheManagerConfiguration.class);
      context.refresh();

      assertThat(context.getBeansOfType(CacheInterceptor.class)).hasSize(1);
    }
  }

  @Test
  void shouldConfigureShedLockBeans() {
    final LockProvider redisLockProvider = redisConfig.redisLockProvider(connectionFactory);
    final LockConfiguration lockConfiguration =
        new LockConfiguration(
            Instant.now(), "testScheduler", Duration.ofSeconds(10), Duration.ZERO);
    Mockito.when(lockProvider.lock(lockConfiguration)).thenReturn(Optional.empty());

    final LockingTaskExecutor lockingTaskExecutor = redisConfig.lockingTaskExecutor(lockProvider);
    final Runnable task = Mockito.mock(Runnable.class);
    lockingTaskExecutor.executeWithLock(task, lockConfiguration);

    assertThat(redisLockProvider).isInstanceOf(RedisLockProvider.class);
    assertThat(lockingTaskExecutor).isInstanceOf(DefaultLockingTaskExecutor.class);
    Mockito.verify(lockProvider).lock(lockConfiguration);
    Mockito.verifyNoInteractions(task);
  }

  @Configuration(proxyBeanMethods = false)
  static class TestCacheManagerConfiguration {

    @Bean
    CacheManager cacheManager() {
      return new ConcurrentMapCacheManager();
    }

    @Bean
    RedisConnectionFactory connectionFactory() {
      return mock(RedisConnectionFactory.class);
    }

    @Bean
    @Primary
    LockProvider lockProvider() {
      return mock(LockProvider.class);
    }
  }
}
