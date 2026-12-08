package com.architecture.hexagonal.infrastructure.outbound.database.redis.data.outbox;

import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.payload.PayloadDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.time.DateDao;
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
    PayloadDao payload,
    StatusVo status,
    Integer retryCount,
    DateDao createdAt,
    DateDao processedAt)
    implements Serializable {

  @Serial private static final long serialVersionUID = 1L;
}
