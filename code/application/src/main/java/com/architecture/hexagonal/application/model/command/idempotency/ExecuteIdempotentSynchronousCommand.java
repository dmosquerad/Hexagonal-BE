package com.architecture.hexagonal.application.model.command.idempotency;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import java.util.function.Supplier;
import lombok.Builder;

@Builder
public record ExecuteIdempotentSynchronousCommand<T>(
    @NotNull UUID idempotencyId, @NotNull Supplier<T> action, @NotNull Class<T> resultType) {}
