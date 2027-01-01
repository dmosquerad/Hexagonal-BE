package com.architecture.hexagonal.application.databuilder.model.command.user;

import com.architecture.hexagonal.application.model.command.user.UpdateUserCommand;
import com.architecture.hexagonal.domain.databuilder.model.vo.email.EmailVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.email.EmailVo;
import java.util.UUID;
import lombok.Builder;

@Builder
public class UpdateUserInputTestDataBuilder {

  @Builder.Default private UUID userId = UUID.fromString("4059510b-ceb3-4d4c-913e-1759acbd62a4");

  @Builder.Default private String name = "Updated Name";

  @Builder.Default private EmailVo email = EmailVoTestDataBuilder.builder().build().emailVo();

  @Builder.Default private String description = "Test user description";

  public UpdateUserCommand updateUserInput() {
    return UpdateUserCommand.builder()
        .userId(userId)
        .name(name)
        .email(email)
        .description(description)
        .build();
  }
}
