package com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.payload;

import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.payload.MessageHeaderDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.time.DateDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.time.DateDaoTestDataBuilder;
import java.util.UUID;
import lombok.Builder;

@Builder
public class MessageHeaderDaoTestDataBuilder {

  @Builder.Default
  private UUID messageId = UUID.fromString("4059510b-ceb3-4d4c-913e-1759acbd63b1");

  @Builder.Default
  private DateDao messageDate = DateDaoTestDataBuilder.builder().build().dateDao();

  public MessageHeaderDao messageHeaderDao() {
    return MessageHeaderDao.builder().messageId(messageId).messageDate(messageDate).build();
  }
}
