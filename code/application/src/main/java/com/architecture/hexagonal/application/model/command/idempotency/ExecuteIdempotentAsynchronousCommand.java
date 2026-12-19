package com.architecture.hexagonal.application.model.command.idempotency;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.Builder;

@Builder
public record ExecuteIdempotentAsynchronousCommand(
    @NotNull UUID idempotencyId, @NotNull Runnable action) {}
