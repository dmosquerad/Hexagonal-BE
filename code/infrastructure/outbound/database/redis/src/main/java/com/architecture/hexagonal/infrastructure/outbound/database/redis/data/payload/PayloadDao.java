package com.architecture.hexagonal.infrastructure.outbound.database.redis.data.payload;

import java.io.Serial;
import java.io.Serializable;
import lombok.Builder;

@Builder
public record PayloadDao(MessageHeaderDao messageHeader, Object data) implements Serializable {
  @Serial private static final long serialVersionUID = 1L;
}
