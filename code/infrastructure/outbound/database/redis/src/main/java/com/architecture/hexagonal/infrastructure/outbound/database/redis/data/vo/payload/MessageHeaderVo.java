package com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.payload;

import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.time.DateVo;
import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;
import lombok.Builder;

@Builder
public record MessageHeaderVo(UUID messageId, DateVo messageDate) implements Serializable {
  @Serial private static final long serialVersionUID = 1L;
}
