package com.architecture.hexagonal.domain.databuilder.model.vo.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import java.util.UUID;
import lombok.Builder;

@Builder
public class IdempotencyRequestTestDataBuilder<T> {

  @Builder.Default
  private UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000001");

  @Builder.Default private String method = "POST";

  @Builder.Default private String path = "/users";

  @Builder.Default private T body = null;

  public IdempotencyRequest<T> idempotencyRequest() {
    return IdempotencyRequest.<T>builder()
        .idempotencyId(idempotencyId)
        .method(method)
        .path(path)
        .body(body)
        .build();
  }
}
