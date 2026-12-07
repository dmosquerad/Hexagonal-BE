package com.architecture.hexagonal.infrastructure.bus.handler.decorator;

import com.architecture.hexagonal.infrastructure.bus.handler.context.HandlerExecutionContext;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Role;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
public class HandlerExecutionDecorator {

  private final Validator validator;

  public <R> R decorate(final @NonNull HandlerExecutionContext<R> executionContext) {
    if (executionContext.message().isPresent()) {
      final Object message = executionContext.message().orElseThrow();
      final Supplier<R> execution =
          () -> {
            final Set<ConstraintViolation<Object>> violations = validator.validate(message);
            if (!violations.isEmpty()) {
              throw new ConstraintViolationException(violations);
            }
            return executionContext.execution().get();
          };
      return HandlerExecutionLoggingDecorator.decorate(
          HandlerExecutionContext.<R>builder()
              .handlerName(executionContext.handlerName())
              .message(Optional.empty())
              .execution(execution)
              .build());
    }

    return HandlerExecutionLoggingDecorator.decorate(
        HandlerExecutionContext.<R>builder()
            .handlerName(executionContext.handlerName())
            .message(Optional.empty())
            .execution(executionContext.execution())
            .build());
  }
}
