package com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.payload;

import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.payload.MessageHeaderVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.payload.PayloadVo;
import java.util.Map;
import lombok.Builder;

@Builder
public class PayloadVoTestDataBuilder {

  @Builder.Default
  private MessageHeaderVo messageHeader =
      MessageHeaderVoTestDataBuilder.builder().build().messageHeaderVo();

  @Builder.Default private Object data = Map.of("userId", "123");

  public PayloadVo payloadVo() {
    return PayloadVo.builder().messageHeader(messageHeader).data(data).build();
  }
}
