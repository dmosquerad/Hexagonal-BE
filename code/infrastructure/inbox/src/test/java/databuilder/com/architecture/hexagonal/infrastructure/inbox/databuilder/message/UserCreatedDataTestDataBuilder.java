package com.architecture.hexagonal.infrastructure.inbox.databuilder.message;

import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserCreatedData;
import lombok.Builder;

@Builder
public class UserCreatedDataTestDataBuilder {

  @Builder.Default private String name = "Created User";
  @Builder.Default private String email = "created@example.com";
  @Builder.Default private String description = "Test user description";

  public UserCreatedData userCreatedData() {
    final UserCreatedData data = new UserCreatedData();
    data.setName(name);
    data.setEmail(email);
    data.setDescription(description);
    return data;
  }
}
