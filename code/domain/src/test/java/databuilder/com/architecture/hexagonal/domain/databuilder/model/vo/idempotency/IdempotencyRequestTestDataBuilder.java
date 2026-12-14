package com.architecture.hexagonal.domain.databuilder.model.vo.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import lombok.Builder;

@Builder
public class IdempotencyRequestTestDataBuilder {

  @Builder.Default private String method = "POST";

  @Builder.Default private String path = "/users";

  @Builder.Default private String email = "test@example.com";

  @Builder.Default private String name = "Test User";

  public IdempotencyRequest idempotencyRequest() {
    return IdempotencyRequest.builder()
        .method(method)
        .path(path)
        .body(IdempotencyRequest.RequestBody.builder().email(email).name(name).build())
        .build();
  }
}
