package com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.databuilder.message;

import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserCreatedData;
import lombok.Builder;

@Builder
public class UserCreatedDataTestDataBuilder {

  @Builder.Default private String name = "John Doe";
  @Builder.Default private String email = "john.doe@example.com";
  @Builder.Default private String description = "Test user description";

  public UserCreatedData userCreatedData() {
    final UserCreatedData data = new UserCreatedData();
    data.setName(name);
    data.setEmail(email);
    data.setDescription(description);
    return data;
  }
}
