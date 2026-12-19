package com.architecture.hexagonal.application.model.command.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import jakarta.validation.constraints.NotNull;
import java.util.function.Supplier;
import lombok.Builder;

@Builder
public record ExecuteIdempotentSynchronousCommand<B, T>(
    @NotNull IdempotencyRequest<B> requestSnapshot,
    @NotNull Supplier<T> action,
    @NotNull Class<T> resultType) {}
