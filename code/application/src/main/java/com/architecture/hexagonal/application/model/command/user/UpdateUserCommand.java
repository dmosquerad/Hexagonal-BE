package com.architecture.hexagonal.application.model.command.user;

import com.architecture.hexagonal.domain.model.vo.email.EmailVo;
import java.util.Objects;
import java.util.UUID;
import lombok.Builder;

@Builder
public record UpdateUserCommand(UUID userId, String name, EmailVo email, String description) {

  public UpdateUserCommand {
    if (!Objects.nonNull(userId)) {
      throw new IllegalArgumentException("userId must not be null");
    }
    if (!Objects.nonNull(name)) {
      throw new IllegalArgumentException("name must not be null");
    }
    if (!Objects.nonNull(email)) {
      throw new IllegalArgumentException("email must not be null");
    }
  }
}
