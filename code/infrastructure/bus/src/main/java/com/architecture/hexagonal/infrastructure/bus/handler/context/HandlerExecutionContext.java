package com.architecture.hexagonal.infrastructure.bus.handler.context;

import java.util.Optional;
import java.util.function.Supplier;
import lombok.Builder;

@Builder
public record HandlerExecutionContext<R>(
    String handlerName, Optional<Object> message, Supplier<R> execution) {}
