package com.architecture.hexagonal.domain.databuilder.model.vo.outbox;

import com.architecture.hexagonal.domain.model.vo.outbox.SchedulerOutboxConfigurationVo;
import java.time.Duration;
import lombok.Builder;

@Builder
public class SchedulerOutboxConfigurationVoTestDataBuilder {

  @Builder.Default private Duration pollingInterval = Duration.parse("PT1M");

  @Builder.Default private Duration lockAtMostFor = Duration.parse("PT10M");

  @Builder.Default private int maxRetries = 5;

  public SchedulerOutboxConfigurationVo schedulerOutboxConfigurationVo() {
    return SchedulerOutboxConfigurationVo.builder()
        .pollingInterval(pollingInterval)
        .lockAtMostFor(lockAtMostFor)
        .maxRetries(maxRetries)
        .build();
  }
}
