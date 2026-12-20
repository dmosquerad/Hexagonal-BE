package com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.idempotency.IdempotencySynchronousRedisData;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencySynchronousRedisKeyVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.config.MapstructConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapstructConfig.class)
public interface IdempotencySynchronousRedisMapper {

  @Mapping(target = "body", source = "body")
  IdempotencySynchronousRedisKeyVo<Object> toIdempotencySynchronousRedisKeyVo(
      IdempotencyRequest<?> request);

  @Mapping(target = "key", source = "request")
  @Mapping(target = "value", ignore = true)
  IdempotencySynchronousRedisData<Object, Void> toIdempotencySynchronousRedisData(
      IdempotencyRequest<?> request);

  @Mapping(target = "key", source = "request")
  @Mapping(target = "value.status", constant = IdempotencyClaimStatus.Naming.PROCESSING)
  @Mapping(target = "value.result", ignore = true)
  IdempotencySynchronousRedisData<Object, Void> toIdempotencySynchronousProcessingRedisData(
      IdempotencyRequest<?> request);

  @Mapping(target = "key", source = "request")
  @Mapping(target = "value.status", constant = IdempotencyClaimStatus.Naming.COMPLETED)
  @Mapping(target = "value.result", source = "result")
  IdempotencySynchronousRedisData<Object, Object> toIdempotencySynchronousCompletedRedisData(
      IdempotencyRequest<?> request, Object result);
}
