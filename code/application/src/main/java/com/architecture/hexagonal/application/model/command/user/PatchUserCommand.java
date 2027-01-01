package com.architecture.hexagonal.application.model.command.user;

import com.architecture.hexagonal.application.model.vo.patch.PatchField;
import com.architecture.hexagonal.domain.model.vo.email.EmailVo;
import java.util.Objects;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PatchUserCommand(
    UUID userId,
    PatchField<String> name,
    PatchField<EmailVo> email,
    PatchField<String> description) {

  public PatchUserCommand {
    if (!Objects.nonNull(userId)) {
      throw new IllegalArgumentException("userId must not be null");
    }
    if (!Objects.nonNull(name)) {
      throw new IllegalArgumentException("name must not be null");
    }
    if (name.present() && !Objects.nonNull(name.value())) {
      throw new IllegalArgumentException("name value must not be null when present");
    }
    if (!Objects.nonNull(email)) {
      throw new IllegalArgumentException("email must not be null");
    }
    if (email.present() && !Objects.nonNull(email.value())) {
      throw new IllegalArgumentException("email value must not be null when present");
    }
    if (!Objects.nonNull(description)) {
      throw new IllegalArgumentException("description must not be null");
    }
  }
}
