package com.architecture.hexagonal.infrastructure.outbound.configuration.integration.adapter;

import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyTtlConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyTtlConfigurationVo;
import com.architecture.hexagonal.infrastructure.outbound.configuration.adapter.IdempotencyConfigurationAdapterImpl;
import com.architecture.hexagonal.infrastructure.outbound.configuration.config.TestApplication;
import java.time.Duration;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest(classes = IdempotencyConfigurationAdapterImpl.class)
@ContextConfiguration(classes = TestApplication.class)
class IdempotencyConfigurationAdapterImplTestIT {

  @Autowired private IdempotencyConfigurationAdapterImpl idempotencyConfigurationAdapterImpl;

  @Test
  void getTtlConfigurationShouldReturnValuesFromConfigurationProperties() {
    final IdempotencyTtlConfigurationVo expected =
        IdempotencyTtlConfigurationVoTestDataBuilder.builder()
            .processingTtl(Duration.ofMinutes(5))
            .build()
            .idempotencyTtlConfigurationVo();

    Assertions.assertThat(idempotencyConfigurationAdapterImpl.getTtlConfiguration())
        .isEqualTo(expected);
  }
}
