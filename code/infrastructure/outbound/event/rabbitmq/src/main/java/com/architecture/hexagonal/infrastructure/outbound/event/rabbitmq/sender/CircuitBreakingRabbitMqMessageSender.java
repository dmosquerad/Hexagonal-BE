package com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.sender;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class CircuitBreakingRabbitMqMessageSender {

  private final StreamBridge streamBridge;

  @CircuitBreaker(name = "rabbitmq-publisher", fallbackMethod = "sendFallback")
  public boolean send(final String bindingName, final Object payload) {
    if (!streamBridge.send(bindingName, MessageBuilder.withPayload(payload).build())) {
      throw new IllegalStateException("RabbitMQ send returned false for binding " + bindingName);
    }
    return true;
  }

  private boolean sendFallback(
      final String bindingName, final Object payload, final RuntimeException ex) {
    log.warn(
        "RabbitMQ send failed for binding {} with payload {}: {}",
        bindingName,
        payload,
        ex.toString());
    return false;
  }
}
