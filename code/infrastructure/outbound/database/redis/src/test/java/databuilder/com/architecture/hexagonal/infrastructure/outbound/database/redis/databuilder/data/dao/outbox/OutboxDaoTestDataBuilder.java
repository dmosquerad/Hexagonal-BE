package com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.dao.outbox;

import com.architecture.hexagonal.domain.model.vo.payload.ActionType;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.outbox.OutboxDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.payload.PayloadVoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.time.DateVoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.payload.PayloadVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.time.DateVo;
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
  private PayloadVo payload =
      PayloadVoTestDataBuilder.builder().data(null).build().payloadVo();

  @Builder.Default private StatusVo status = StatusVo.PENDING;
  @Builder.Default private Integer retryCount = 0;
  @Builder.Default private DateVo createdAt = DateVoTestDataBuilder.builder().build().dateVo();
  @Builder.Default private DateVo processedAt = DateVoTestDataBuilder.builder().build().dateVo();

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
