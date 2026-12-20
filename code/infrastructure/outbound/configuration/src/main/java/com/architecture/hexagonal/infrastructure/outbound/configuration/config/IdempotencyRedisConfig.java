package com.architecture.hexagonal.infrastructure.outbound.configuration.config;

import java.time.Duration;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "idempotency.redis")
public class IdempotencyRedisConfig {
  private Duration processingTtl;
  private Duration completedTtl;
}
