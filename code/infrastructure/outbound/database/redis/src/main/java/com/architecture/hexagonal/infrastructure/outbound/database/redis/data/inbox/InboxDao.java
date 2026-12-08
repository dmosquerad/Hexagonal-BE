package com.architecture.hexagonal.infrastructure.outbound.database.redis.data.inbox;

import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.payload.PayloadDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.time.DateDao;
import java.io.Serial;
import java.io.Serializable;
import lombok.Builder;

@Builder
public record InboxDao(
    PayloadDao payload,
    AggregateTypeVo aggregateType,
    Object aggregateId,
    String action,
    StatusVo status,
    int retryCount,
    DateDao createdAt,
    DateDao processedAt)
    implements Serializable {
  @Serial private static final long serialVersionUID = 1L;
}
