package com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.idempotency.IdempotencySynchronousDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.idempotency.IdempotencySynchronousDao.IdempotencySynchronousKeyDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.idempotency.IdempotencySynchronousDao.IdempotencySynchronousValueDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.config.MapstructConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapstructConfig.class)
public interface IdempotencySynchronousRedisMapper {

  @Mapping(target = "body", source = "body")
  IdempotencySynchronousKeyDao<Object> toIdempotencySynchronousKeyDao(
      IdempotencyRequest<?> request);

  @Mapping(target = "key", source = "request")
  @Mapping(target = "value", ignore = true)
  IdempotencySynchronousDao<Object, Void> toIdempotencySynchronousDao(IdempotencyRequest<?> request);

  @Mapping(target = "key", source = "request")
  @Mapping(target = "value.status", constant = IdempotencyClaimStatus.Naming.PROCESSING)
  @Mapping(target = "value.result", ignore = true)
  IdempotencySynchronousDao<Object, Void> toProcessingIdempotencySynchronousDao(
      IdempotencyRequest<?> request);

  default <T> IdempotencySynchronousDao<?, T> toCompletedIdempotencySynchronousDao(
      final IdempotencyRequest<?> request, final T result) {
    return request == null
        ? null
        : IdempotencySynchronousDao.<Object, T>builder()
            .key(toIdempotencySynchronousKeyDao(request))
            .value(
                IdempotencySynchronousValueDao.<T>builder()
                    .status(IdempotencyClaimStatus.COMPLETED)
                    .result(result)
                    .build())
            .build();
  }
}
