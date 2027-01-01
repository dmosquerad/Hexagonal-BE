package com.architecture.hexagonal.application.model.command.user;

import com.architecture.hexagonal.domain.model.vo.email.EmailVo;
import java.util.Objects;
import lombok.Builder;

@Builder
public record CreateUserCommand(EmailVo email, String name, String description) {

  public CreateUserCommand {
    if (!Objects.nonNull(email)) {
      throw new IllegalArgumentException("email must not be null");
    }
    if (!Objects.nonNull(name)) {
      throw new IllegalArgumentException("name must not be null");
    }
  }
}
