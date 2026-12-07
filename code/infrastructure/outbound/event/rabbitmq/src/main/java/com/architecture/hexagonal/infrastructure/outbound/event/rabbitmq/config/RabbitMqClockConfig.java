package com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.config;

import java.time.Clock;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Role;

@Configuration
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
public class RabbitMqClockConfig {

  @NoArgsConstructor(access = AccessLevel.PRIVATE)
  public static final class RabbitMqBeanNaming {

    public static final String RABBIT_MQ_CLOCK = "rabbitMqClock";
  }

  @Bean(RabbitMqBeanNaming.RABBIT_MQ_CLOCK)
  public Clock rabbitMqClock() {
    return Clock.systemUTC();
  }
}
