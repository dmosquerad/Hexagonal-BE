package com.architecture.hexagonal.infrastructure.bus.handler;

import java.util.Optional;
import java.util.function.Supplier;
import lombok.Builder;

@Builder
public record HandlerExecutionContext<R>(
    Class<?> handlerType, Optional<Object> message, Supplier<R> execution) {}
