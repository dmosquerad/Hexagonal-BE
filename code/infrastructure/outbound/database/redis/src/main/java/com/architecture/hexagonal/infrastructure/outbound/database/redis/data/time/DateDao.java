package com.architecture.hexagonal.infrastructure.outbound.database.redis.data.time;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.time.ZoneId;
import lombok.Builder;

@Builder
public record DateDao(Instant date, ZoneId zone) implements Serializable {
  @Serial private static final long serialVersionUID = 1L;
}
