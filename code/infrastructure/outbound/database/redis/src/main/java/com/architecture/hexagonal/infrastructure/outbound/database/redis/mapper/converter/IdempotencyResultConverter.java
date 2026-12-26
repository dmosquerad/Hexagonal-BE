package com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.converter;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyResult;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyResultValue;
import java.util.Optional;
import java.util.UUID;
import lombok.experimental.UtilityClass;
import org.mapstruct.Named;

@UtilityClass
public final class IdempotencyResultConverter {

  public static final String EMPTY_RESULT = "emptyResult";
  public static final String IDEMPOTENCY_RESULT = "idempotencyResult";

  @Named(EMPTY_RESULT)
  public static Optional<Void> emptyResult(final IdempotencyClaimStatus status) {
    return Optional.empty();
  }

  @Named(IDEMPOTENCY_RESULT)
  public static <T> IdempotencyResult<T> idempotencyResult(
      final UUID idempotencyId, final IdempotencyClaimStatus status, final Optional<T> result) {
    return IdempotencyResult.<T>builder()
        .idempotencyKey(idempotencyId)
        .value(IdempotencyResultValue.<T>builder().status(status).result(result).build())
        .build();
  }
}
