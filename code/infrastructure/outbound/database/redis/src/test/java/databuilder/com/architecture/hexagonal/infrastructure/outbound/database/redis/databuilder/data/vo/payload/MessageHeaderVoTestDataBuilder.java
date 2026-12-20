package com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.payload;

import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.payload.MessageHeaderVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.time.DateVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.time.DateVoTestDataBuilder;
import java.util.UUID;
import lombok.Builder;

@Builder
public class MessageHeaderVoTestDataBuilder {

  @Builder.Default
  private UUID messageId = UUID.fromString("4059510b-ceb3-4d4c-913e-1759acbd63b1");

  @Builder.Default
  private DateVo messageDate = DateVoTestDataBuilder.builder().build().dateVo();

  public MessageHeaderVo messageHeaderVo() {
    return MessageHeaderVo.builder().messageId(messageId).messageDate(messageDate).build();
  }
}
