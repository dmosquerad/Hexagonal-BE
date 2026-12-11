package com.architecture.hexagonal.domain.model.vo.idempotency;

import java.util.UUID;
import lombok.Builder;
import lombok.NonNull;

@Builder
public record IdempotencyRequest<T>(
    @NonNull UUID idempotencyId, String method, String path, T body) {}
