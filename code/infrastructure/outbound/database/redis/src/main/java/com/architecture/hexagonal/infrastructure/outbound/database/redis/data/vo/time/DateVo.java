package com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.time;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.time.ZoneId;
import lombok.Builder;

@Builder
public record DateVo(Instant date, ZoneId zone) implements Serializable {
  @Serial private static final long serialVersionUID = 1L;
}
