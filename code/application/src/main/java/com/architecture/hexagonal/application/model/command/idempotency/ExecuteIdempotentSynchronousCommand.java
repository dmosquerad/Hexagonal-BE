package com.architecture.hexagonal.application.model.command.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequestSnapshot;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import java.util.function.Supplier;
import lombok.Builder;

@Builder
public record ExecuteIdempotentSynchronousCommand<T>(
    @NotNull UUID idempotencyId,
    @NotBlank String requestFingerprint,
    @NotNull IdempotencyRequestSnapshot requestSnapshot,
    @NotNull Supplier<T> action,
    @NotNull Class<T> resultType) {}
