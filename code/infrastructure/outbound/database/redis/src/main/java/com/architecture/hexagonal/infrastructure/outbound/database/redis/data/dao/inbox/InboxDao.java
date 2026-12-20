package com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.inbox;

import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.payload.PayloadVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.time.DateVo;
import java.io.Serial;
import java.io.Serializable;
import lombok.Builder;

@Builder
public record InboxDao(
    PayloadVo payload,
    AggregateTypeVo aggregateType,
    Object aggregateId,
    String action,
    StatusVo status,
    int retryCount,
    DateVo createdAt,
    DateVo processedAt)
    implements Serializable {
  @Serial private static final long serialVersionUID = 1L;
}
