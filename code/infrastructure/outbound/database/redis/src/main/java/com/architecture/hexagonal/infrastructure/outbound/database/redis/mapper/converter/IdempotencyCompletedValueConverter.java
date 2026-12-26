package com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.converter;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencySynchronousRedisValueVo;
import lombok.experimental.UtilityClass;
import org.mapstruct.Context;
import org.mapstruct.Named;

@UtilityClass
public final class IdempotencyCompletedValueConverter {

  public static final String COMPLETED_VALUE = "completedValue";

  @Named(COMPLETED_VALUE)
  public static IdempotencySynchronousRedisValueVo<Object, Object> completedValue(
      final IdempotencyRequest<?> request, @Context final Object result) {
    return IdempotencySynchronousRedisValueVo.of(
        IdempotencyClaimStatus.COMPLETED, request.body(), result);
  }
}
