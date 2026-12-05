package com.architecture.hexagonal.infrastructure.bus.databuilder.handler.context;

import com.architecture.hexagonal.infrastructure.bus.handler.context.HandlerExecutionContext;
import java.util.Optional;
import java.util.function.Supplier;
import lombok.Builder;

@Builder
public class HandlerExecutionContextTestDataBuilder<R> {

  @Builder.Default private String handlerName = HandlerExecutionContext.class.getSimpleName();
  @Builder.Default private Optional<Object> message = Optional.empty();
  @Builder.Default private Supplier<R> execution = () -> null;

  public HandlerExecutionContext<R> handlerExecutionContext() {
    return HandlerExecutionContext.<R>builder()
        .handlerName(handlerName)
        .message(message)
        .execution(execution)
        .build();
  }
}
