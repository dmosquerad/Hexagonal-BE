package com.architecture.hexagonal.domain.model.vo.idempotency;

import java.util.Optional;
import lombok.Builder;
import lombok.NonNull;

@Builder
public record IdempotencyResultValue<T>(
    @NonNull IdempotencyClaimStatus status, @NonNull Optional<T> result) {}
