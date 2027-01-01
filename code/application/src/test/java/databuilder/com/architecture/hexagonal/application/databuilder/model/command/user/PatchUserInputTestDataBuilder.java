package com.architecture.hexagonal.application.databuilder.model.command.user;

import com.architecture.hexagonal.application.model.command.user.PatchUserCommand;
import com.architecture.hexagonal.application.model.vo.patch.PatchField;
import com.architecture.hexagonal.domain.databuilder.model.vo.email.EmailVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.email.EmailVo;
import java.util.UUID;
import lombok.Builder;

@Builder
public class PatchUserInputTestDataBuilder {

  @Builder.Default private UUID userId = UUID.fromString("4059510b-ceb3-4d4c-913e-1759acbd62a4");

  @Builder.Default private PatchField<String> name = PatchField.present("Patched Name");

  @Builder.Default
  private PatchField<EmailVo> email =
      PatchField.present(EmailVoTestDataBuilder.builder().build().emailVo());

  @Builder.Default
  private PatchField<String> description = PatchField.present("Test user description");

  public PatchUserCommand patchUserInput() {
    return PatchUserCommand.builder()
        .userId(userId)
        .name(name)
        .email(email)
        .description(description)
        .build();
  }
}
