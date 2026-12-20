package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.integration.controller;

import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.adapter.mail.impl.EmailControllerAdapterImpl;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.adapter.user.impl.UserControllerAdapterImpl;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.config.RestClockConfig;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.controller.email.impl.EmailControllerImpl;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.controller.user.impl.UserControllerImpl;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.exception.RestControllerExceptionHandler;
import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadRegistry;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import java.time.Duration;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@SpringBootTest(
    classes = RestResilienceTestIT.TestConfig.class,
    properties = "spring.config.import=classpath:application-restserver.yml")
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class RestResilienceTestIT {

  @Configuration(proxyBeanMethods = false)
  @EnableAutoConfiguration
  @Import({
    UserControllerImpl.class,
    EmailControllerImpl.class,
    RestClockConfig.class,
    RestControllerExceptionHandler.class
  })
  static class TestConfig {}

  @Autowired MockMvc mockMvc;
  @Autowired RateLimiterRegistry rateLimiters;
  @Autowired BulkheadRegistry bulkheads;
  @MockitoBean UserControllerAdapterImpl userAdapter;
  @MockitoBean EmailControllerAdapterImpl emailAdapter;

  @Test
  void rateLimitRejectsTheSixtyFirstRequestButNotAnotherEndpoint() throws Exception {
    mockMvc
        .perform(MockMvcRequestBuilders.get("/users"))
        .andExpect(MockMvcResultMatchers.status().isOk());
    final RateLimiter rateLimiter = rateLimiters.find("get-all-users").orElseThrow();
    Assertions.assertEquals(60, rateLimiter.getRateLimiterConfig().getLimitForPeriod());
    Assertions.assertEquals(
        Duration.ofMinutes(1), rateLimiter.getRateLimiterConfig().getLimitRefreshPeriod());
    for (int i = 0; i < 59; i++) {
      Assertions.assertTrue(rateLimiter.acquirePermission());
    }
    Assertions.assertFalse(rateLimiter.acquirePermission());

    mockMvc
        .perform(MockMvcRequestBuilders.get("/users"))
        .andExpect(MockMvcResultMatchers.status().isTooManyRequests())
        .andExpect(MockMvcResultMatchers.jsonPath("$.status").value(429));
    mockMvc
        .perform(MockMvcRequestBuilders.get("/emails/blocks"))
        .andExpect(MockMvcResultMatchers.status().isOk());
    Assertions.assertEquals(
        60,
        rateLimiters
            .find("get-blocked-rules")
            .orElseThrow()
            .getRateLimiterConfig()
            .getLimitForPeriod());
  }

  @Test
  void bulkheadRejectsTheTwentyFirstConcurrentRequestAndReleasesCapacity() throws Exception {
    mockMvc
        .perform(MockMvcRequestBuilders.get("/users"))
        .andExpect(MockMvcResultMatchers.status().isOk());
    final Bulkhead bulkhead = bulkheads.find("get-all-users").orElseThrow();
    Assertions.assertEquals(20, bulkhead.getBulkheadConfig().getMaxConcurrentCalls());
    for (int i = 0; i < 20; i++) {
      Assertions.assertTrue(bulkhead.tryAcquirePermission());
    }
    try {
      mockMvc
          .perform(MockMvcRequestBuilders.get("/users"))
          .andExpect(MockMvcResultMatchers.status().isServiceUnavailable())
          .andExpect(MockMvcResultMatchers.jsonPath("$.status").value(503));
      mockMvc
          .perform(MockMvcRequestBuilders.get("/emails/blocks"))
          .andExpect(MockMvcResultMatchers.status().isOk());
      Assertions.assertEquals(
          20,
          bulkheads
              .find("get-blocked-rules")
              .orElseThrow()
              .getBulkheadConfig()
              .getMaxConcurrentCalls());
    } finally {
      for (int i = 0; i < 20; i++) {
        bulkhead.releasePermission();
      }
    }
    mockMvc
        .perform(MockMvcRequestBuilders.get("/users"))
        .andExpect(MockMvcResultMatchers.status().isOk());
  }
}
