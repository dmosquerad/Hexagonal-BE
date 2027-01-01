package com.architecture.hexagonal.application.model.query.user;

import java.util.Objects;
import java.util.UUID;
import lombok.Builder;

@Builder
public record FindUserByUserIdQuery(UUID userId) {

  public FindUserByUserIdQuery {
    if (!Objects.nonNull(userId)) {
      throw new IllegalArgumentException("userId must not be null");
    }
  }
}
