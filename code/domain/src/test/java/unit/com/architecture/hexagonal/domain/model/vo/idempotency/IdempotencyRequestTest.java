package com.architecture.hexagonal.domain.model.vo.idempotency;

import static org.assertj.core.api.Assertions.assertThat;

import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyRequestTestDataBuilder;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class IdempotencyRequestTest {

  @Test
  void fingerprintShouldPreserveExistingRequestIdentity() {
    final IdempotencyRequest request =
        IdempotencyRequestTestDataBuilder.builder().build().idempotencyRequest();

    assertThat(request.idempotencyId())
        .isEqualTo(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    assertThat(request.fingerprint())
        .isEqualTo("9295efac02595262ac6f5f1de856b34250e47a1eb110f1b4ff0a899654b48dbd");
  }
}
