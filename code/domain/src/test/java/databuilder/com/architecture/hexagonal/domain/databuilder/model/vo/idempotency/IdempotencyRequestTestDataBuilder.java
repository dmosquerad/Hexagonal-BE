package com.architecture.hexagonal.domain.databuilder.model.vo.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import java.util.UUID;
import lombok.Builder;

@Builder
public class IdempotencyRequestTestDataBuilder {

  @Builder.Default
  private UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000001");

  @Builder.Default private String method = "POST";

  @Builder.Default private String path = "/users";

  @Builder.Default private String email = "test@example.com";

  @Builder.Default private String name = "Test User";

  public IdempotencyRequest idempotencyRequest() {
    return IdempotencyRequest.builder()
        .idempotencyId(idempotencyId)
        .method(method)
        .path(path)
        .body(IdempotencyRequest.RequestBody.builder().email(email).name(name).build())
        .build();
  }
}
