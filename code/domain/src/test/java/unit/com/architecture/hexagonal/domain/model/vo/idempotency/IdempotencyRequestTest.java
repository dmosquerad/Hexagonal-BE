package com.architecture.hexagonal.domain.model.vo.idempotency;

import static org.assertj.core.api.Assertions.assertThat;

import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyRequestTestDataBuilder;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class IdempotencyRequestTest {

  @Test
  void shouldRetainGenericRequestBody() {
    final IdempotencyRequest<String> request =
        IdempotencyRequestTestDataBuilder.builder().build().idempotencyRequest();

    assertThat(request.idempotencyId())
        .isEqualTo(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    assertThat(request.body()).isEqualTo("test@example.com|Test User");
  }
}
