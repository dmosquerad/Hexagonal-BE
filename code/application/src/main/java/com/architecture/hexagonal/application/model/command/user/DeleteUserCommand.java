package com.architecture.hexagonal.application.model.command.user;

import java.util.Objects;
import java.util.UUID;
import lombok.Builder;

@Builder
public record DeleteUserCommand(UUID userId) {

  public DeleteUserCommand {
    if (!Objects.nonNull(userId)) {
      throw new IllegalArgumentException("userId must not be null");
    }
  }
}
