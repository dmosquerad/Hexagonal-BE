package com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.outbox;

import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.payload.PayloadVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.time.DateVo;
import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;
import lombok.Builder;

@Builder
public record OutboxDao(
    UUID outboxId,
    AggregateTypeVo aggregateType,
    Object aggregateId,
    String action,
    PayloadVo payload,
    StatusVo status,
    Integer retryCount,
    DateVo createdAt,
    DateVo processedAt)
    implements Serializable {

  @Serial private static final long serialVersionUID = 1L;
}
