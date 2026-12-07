package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.config;

import java.time.Clock;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Role;

@Configuration
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
public class RestClockConfig {

  @NoArgsConstructor(access = AccessLevel.PRIVATE)
  public static final class RestBeanNaming {

    public static final String REST_CLOCK = "restClock";
  }

  @Bean(RestBeanNaming.REST_CLOCK)
  public Clock restClock() {
    return Clock.systemUTC();
  }
}
