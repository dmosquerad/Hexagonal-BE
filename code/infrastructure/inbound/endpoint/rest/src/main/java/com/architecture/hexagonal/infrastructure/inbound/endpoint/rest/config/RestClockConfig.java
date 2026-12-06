package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.config;

import java.time.Clock;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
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
