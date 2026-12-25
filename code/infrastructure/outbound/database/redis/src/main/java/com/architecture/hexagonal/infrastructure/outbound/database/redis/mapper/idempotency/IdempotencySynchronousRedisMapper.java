package com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.idempotency.IdempotencySynchronousRedisData;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencySynchronousRedisKeyVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencySynchronousRedisValueVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.config.MapstructConfig;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.converter.IdempotencyBodyFingerprintConverter;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.converter.IdempotencyCompletedValueConverter;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(
    config = MapstructConfig.class,
    uses = {IdempotencyBodyFingerprintConverter.class, IdempotencyCompletedValueConverter.class})
public interface IdempotencySynchronousRedisMapper {

  IdempotencySynchronousRedisKeyVo toIdempotencySynchronousRedisKeyVo(
      IdempotencyRequest<?> request);

  @Mapping(target = "key", source = "request")
  @Mapping(target = "value", ignore = true)
  IdempotencySynchronousRedisData<Object, Void> toIdempotencySynchronousRedisData(
      IdempotencyRequest<?> request);

  @Mapping(target = "key", source = "request")
  @Mapping(target = "value", source = "request", qualifiedByName = "processingValue")
  IdempotencySynchronousRedisData<Object, Void> toIdempotencySynchronousProcessingRedisData(
      IdempotencyRequest<?> request);

  @Named("processingValue")
  @Mapping(target = "status", constant = IdempotencyClaimStatus.Naming.PROCESSING)
  @Mapping(target = "body", source = "body")
  @Mapping(
      target = "bodyFingerprint",
      source = "body",
      qualifiedByName = IdempotencyBodyFingerprintConverter.FINGERPRINT_BODY)
  @Mapping(target = "result", ignore = true)
  IdempotencySynchronousRedisValueVo<Object, Void> toProcessingValue(IdempotencyRequest<?> request);

  @Mapping(target = "key", source = "request")
  @Mapping(
      target = "value",
      source = "request",
      qualifiedByName = IdempotencyCompletedValueConverter.COMPLETED_VALUE)
  IdempotencySynchronousRedisData<Object, Object> toIdempotencySynchronousCompletedRedisData(
      IdempotencyRequest<?> request, @Context Object result);
}
