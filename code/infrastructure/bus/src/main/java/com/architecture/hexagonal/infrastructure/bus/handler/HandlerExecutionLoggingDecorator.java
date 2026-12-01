package com.architecture.hexagonal.infrastructure.bus.handler;

import java.time.Duration;
import java.time.Instant;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@UtilityClass
public class HandlerExecutionLoggingDecorator {

  public static <R> R decorate(final HandlerExecutionContext<R> executionContext) {
    final Instant startTime = Instant.now();
    final String handler = executionContext.handlerType().getSimpleName();
    try {
      final R result = executionContext.execution().get();
      log.info(
          "{} completed in {} ms", handler, Duration.between(startTime, Instant.now()).toMillis());
      return result;
    } catch (final RuntimeException exception) {
      log.error(
          "{} failed in {} ms ({})",
          handler,
          Duration.between(startTime, Instant.now()).toMillis(),
          exception.getClass().getSimpleName());
      throw exception;
    }
  }
}
