package com.architecture.hexagonal.domain.model.vo.idempotency;

import java.util.UUID;
import lombok.Builder;
import lombok.NonNull;

@Builder
public record IdempotencyResult<T>(
    @NonNull UUID idempotencyKey, @NonNull IdempotencyResultValue<T> value) {}
