package com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.config;

import java.time.Clock;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Role;

@Configuration
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
public class KafkaClockConfig {

  @NoArgsConstructor(access = AccessLevel.PRIVATE)
  public static final class KafkaBeanNaming {

    public static final String KAFKA_CLOCK = "kafkaClock";
  }

  @Bean(KafkaBeanNaming.KAFKA_CLOCK)
  public Clock kafkaClock() {
    return Clock.systemUTC();
  }
}
