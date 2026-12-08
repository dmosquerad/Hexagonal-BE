package com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.inbox;

import com.architecture.hexagonal.domain.model.vo.payload.ActionType;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.inbox.InboxDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.payload.PayloadDaoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.time.DateDaoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.payload.PayloadDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.time.DateDao;
import lombok.Builder;

@Builder
public class InboxDaoTestDataBuilder {

  @Builder.Default
  private PayloadDao payload =
      PayloadDaoTestDataBuilder.builder().data(null).build().payloadDao();

  @Builder.Default private AggregateTypeVo aggregateType = AggregateTypeVo.USER;
  @Builder.Default private Object aggregateId = "123";
  @Builder.Default private String action = ActionType.UserActionType.USER_DELETED.name();
  @Builder.Default private StatusVo status = StatusVo.PENDING;
  @Builder.Default private int retryCount = 0;
  @Builder.Default private DateDao createdAt = DateDaoTestDataBuilder.builder().build().dateDao();
  @Builder.Default private DateDao processedAt = DateDaoTestDataBuilder.builder().build().dateDao();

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
