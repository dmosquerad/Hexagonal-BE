package com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.payload;

import java.io.Serial;
import java.io.Serializable;
import lombok.Builder;

@Builder
public record PayloadVo(MessageHeaderVo messageHeader, Object data) implements Serializable {
  @Serial private static final long serialVersionUID = 1L;
}
