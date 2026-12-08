package com.architecture.hexagonal.infrastructure.outbound.database.redis.data.payload;

import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.time.DateDao;
import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;
import lombok.Builder;

@Builder
public record MessageHeaderDao(UUID messageId, DateDao messageDate) implements Serializable {
  @Serial private static final long serialVersionUID = 1L;
}
