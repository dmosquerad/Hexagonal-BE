package com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.databuilder.message;

import com.architecture.hexagonal.contract.outbound.event.rabbitmq.model.UserData;
import com.architecture.hexagonal.domain.model.vo.email.EmailVo;
import com.architecture.hexagonal.domain.databuilder.model.vo.email.EmailVoTestDataBuilder;
import lombok.Builder;

@Builder
public class UserDataTestDataBuilder {

  @Builder.Default
  private String userId = "4059510b-ceb3-4d4c-913e-1759acbd62a4";

  @Builder.Default
  private String name = "Test User";

  @Builder.Default
  private EmailVo email = EmailVoTestDataBuilder.builder()
      .build()
      .emailVo();

  @Builder.Default
  private String description = "Test user description";

  public UserData userData() {
    final UserData userData = new UserData();
    userData.setUserId(userId);
    userData.setName(name);
    userData.setEmail(email.getEmail());
    userData.setDescription(description);

    return userData;
  }
}
