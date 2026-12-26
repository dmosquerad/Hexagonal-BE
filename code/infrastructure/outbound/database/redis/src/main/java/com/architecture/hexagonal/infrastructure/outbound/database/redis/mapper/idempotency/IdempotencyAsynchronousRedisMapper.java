package com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyResult;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyResultValue;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.idempotency.IdempotencyAsynchronousRedisData;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencyAsynchronousRedisKeyVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.config.MapstructConfig;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.converter.IdempotencyResultConverter;
import java.util.UUID;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapstructConfig.class, uses = IdempotencyResultConverter.class)
public interface IdempotencyAsynchronousRedisMapper {

  @Mapping(target = "idempotencyId", source = "idempotencyId")
  IdempotencyAsynchronousRedisKeyVo toIdempotencyAsynchronousRedisKeyVo(UUID idempotencyId);

  @Mapping(target = "key", source = "idempotencyId")
  @Mapping(target = "value.status", constant = IdempotencyClaimStatus.Naming.PROCESSING)
  IdempotencyAsynchronousRedisData toIdempotencyAsynchronousProcessingRedisData(UUID idempotencyId);

  @Mapping(target = "key", source = "idempotencyId")
  @Mapping(target = "value.status", constant = IdempotencyClaimStatus.Naming.COMPLETED)
  IdempotencyAsynchronousRedisData toIdempotencyAsynchronousCompletedRedisData(UUID idempotencyId);

  @Mapping(target = "key", source = "idempotencyId")
  @Mapping(target = "value", ignore = true)
  IdempotencyAsynchronousRedisData toIdempotencyAsynchronousRedisData(UUID idempotencyId);

  @Mapping(target = "idempotencyKey", source = "idempotencyId")
  @Mapping(target = "value", source = "status")
  IdempotencyResult<Void> toIdempotencyResult(UUID idempotencyId, IdempotencyClaimStatus status);

  @Mapping(target = "status", source = "status")
  @Mapping(
      target = "result",
      source = "status",
      qualifiedByName = IdempotencyResultConverter.EMPTY_RESULT)
  IdempotencyResultValue<Void> toIdempotencyResultValue(IdempotencyClaimStatus status);
}
