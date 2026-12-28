package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.config;

import org.openapitools.jackson.nullable.JsonNullableJackson3Module;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.JacksonModule;

@Configuration
public class JsonNullableConfig {

  @Bean
  public JacksonModule jsonNullableJacksonModule() {
    return new JsonNullableJackson3Module();
  }
}
