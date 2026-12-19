package com.architecture.hexagonal.domain.databuilder.model.vo.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyTtlConfigurationVo;
import java.time.Duration;
import lombok.Builder;

@Builder
public class IdempotencyTtlConfigurationVoTestDataBuilder {

  @Builder.Default private Duration processingTtl = Duration.ofSeconds(60);

  @Builder.Default private Duration completedTtl = Duration.ofHours(24);

  public IdempotencyTtlConfigurationVo idempotencyTtlConfigurationVo() {
    return IdempotencyTtlConfigurationVo.builder()
        .processingTtl(processingTtl)
        .completedTtl(completedTtl)
        .build();
  }
}
