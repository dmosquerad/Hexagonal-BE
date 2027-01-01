package com.architecture.hexagonal.application.databuilder.model.command.user;

import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.domain.databuilder.model.vo.email.EmailVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.email.EmailVo;
import lombok.Builder;

@Builder
public class CreateUserInputTestDataBuilder {

  @Builder.Default private EmailVo email = EmailVoTestDataBuilder.builder().build().emailVo();

  @Builder.Default private String name = "Test User";

  @Builder.Default private String description = "Test user description";

  public CreateUserCommand createUserInput() {
    return CreateUserCommand.builder()
        .email(email)
        .name(name)
        .description(description)
        .build();
  }
}
