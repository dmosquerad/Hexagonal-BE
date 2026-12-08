package com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.outbox;

import com.architecture.hexagonal.domain.model.vo.payload.ActionType;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.outbox.OutboxDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.payload.PayloadDaoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.time.DateDaoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.payload.PayloadDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.time.DateDao;
import java.util.UUID;
import lombok.Builder;

@Builder
public class OutboxDaoTestDataBuilder {

  @Builder.Default
  private UUID outboxId = UUID.fromString("ec9633ff-1137-4f3a-87ef-ea7738ad411f");

  @Builder.Default private AggregateTypeVo aggregateType = AggregateTypeVo.USER;
  @Builder.Default private String aggregateId = "123";
  @Builder.Default private String action = ActionType.UserActionType.USER_DELETED.name();

  @Builder.Default
  private PayloadDao payload =
      PayloadDaoTestDataBuilder.builder().data(null).build().payloadDao();

  @Builder.Default private StatusVo status = StatusVo.PENDING;
  @Builder.Default private Integer retryCount = 0;
  @Builder.Default private DateDao createdAt = DateDaoTestDataBuilder.builder().build().dateDao();
  @Builder.Default private DateDao processedAt = DateDaoTestDataBuilder.builder().build().dateDao();

  public OutboxDao outboxDao() {
    return OutboxDao.builder()
        .outboxId(outboxId)
        .aggregateType(aggregateType)
        .aggregateId(aggregateId)
        .action(action)
        .payload(payload)
        .status(status)
        .retryCount(retryCount)
        .createdAt(createdAt)
        .processedAt(processedAt)
        .build();
  }
}
