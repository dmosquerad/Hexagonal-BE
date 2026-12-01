package com.architecture.hexagonal.infrastructure.bus.databuilder.handler;

import com.architecture.hexagonal.infrastructure.bus.handler.HandlerExecutionContext;
import java.util.Optional;
import java.util.function.Supplier;
import lombok.Builder;

@Builder
public class HandlerExecutionContextTestDataBuilder<R> {

  @Builder.Default private Class<?> handlerType = HandlerExecutionContext.class;
  @Builder.Default private Optional<Object> message = Optional.empty();
  @Builder.Default private Supplier<R> execution = () -> null;

  public HandlerExecutionContext<R> handlerExecutionContext() {
    return HandlerExecutionContext.<R>builder()
        .handlerType(handlerType)
        .message(message)
        .execution(execution)
        .build();
  }
}
