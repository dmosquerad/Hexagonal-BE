package com.architecture.hexagonal.infrastructure.outbound.configuration.adapter;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyTtlConfigurationVo;
import com.architecture.hexagonal.domain.port.out.configuration.IdempotencyConfigurationPort;
import com.architecture.hexagonal.infrastructure.outbound.configuration.config.IdempotencyRedisConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class IdempotencyConfigurationAdapterImpl implements IdempotencyConfigurationPort {

  private final IdempotencyRedisConfig idempotencyRedisConfig;

  @Override
  public IdempotencyTtlConfigurationVo getTtlConfiguration() {
    return IdempotencyTtlConfigurationVo.builder()
        .processingTtl(idempotencyRedisConfig.getProcessingTtl())
        .completedTtl(idempotencyRedisConfig.getCompletedTtl())
        .build();
  }
}
