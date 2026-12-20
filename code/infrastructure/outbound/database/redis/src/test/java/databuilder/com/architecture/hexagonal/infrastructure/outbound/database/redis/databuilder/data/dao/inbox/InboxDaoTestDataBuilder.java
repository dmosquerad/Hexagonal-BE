package com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.dao.inbox;

import com.architecture.hexagonal.domain.model.vo.payload.ActionType;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.inbox.InboxDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.payload.PayloadVoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.time.DateVoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.payload.PayloadVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.time.DateVo;
import lombok.Builder;

@Builder
public class InboxDaoTestDataBuilder {

  @Builder.Default
  private PayloadVo payload =
      PayloadVoTestDataBuilder.builder().data(null).build().payloadVo();

  @Builder.Default private AggregateTypeVo aggregateType = AggregateTypeVo.USER;
  @Builder.Default private Object aggregateId = "123";
  @Builder.Default private String action = ActionType.UserActionType.USER_DELETED.name();
  @Builder.Default private StatusVo status = StatusVo.PENDING;
  @Builder.Default private int retryCount = 0;
  @Builder.Default private DateVo createdAt = DateVoTestDataBuilder.builder().build().dateVo();
  @Builder.Default private DateVo processedAt = DateVoTestDataBuilder.builder().build().dateVo();

  public InboxDao inboxDao() {
    return InboxDao.builder()
        .payload(payload)
        .aggregateType(aggregateType)
        .aggregateId(aggregateId)
        .action(action)
        .status(status)
        .retryCount(retryCount)
        .createdAt(createdAt)
        .processedAt(processedAt)
        .build();
  }
}
