package com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.payload;

import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.payload.MessageHeaderDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.payload.PayloadDao;
import java.util.Map;
import lombok.Builder;

@Builder
public class PayloadDaoTestDataBuilder {

  @Builder.Default
  private MessageHeaderDao messageHeader =
      MessageHeaderDaoTestDataBuilder.builder().build().messageHeaderDao();

  @Builder.Default private Object data = Map.of("userId", "123");

  public PayloadDao payloadDao() {
    return PayloadDao.builder().messageHeader(messageHeader).data(data).build();
  }
}
