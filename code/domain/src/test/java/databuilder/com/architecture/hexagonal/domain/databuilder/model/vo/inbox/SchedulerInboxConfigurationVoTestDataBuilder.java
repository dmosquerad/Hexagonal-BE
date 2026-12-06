package com.architecture.hexagonal.domain.databuilder.model.vo.inbox;

import com.architecture.hexagonal.domain.model.vo.inbox.SchedulerInboxConfigurationVo;
import java.time.Duration;
import lombok.Builder;

@Builder
public class SchedulerInboxConfigurationVoTestDataBuilder {

  @Builder.Default private Duration pollingInterval = Duration.parse("PT1M");

  @Builder.Default private Duration lockAtMostFor = Duration.parse("PT10M");

  @Builder.Default private int maxRetries = 5;

  public SchedulerInboxConfigurationVo schedulerInboxConfigurationVo() {
    return SchedulerInboxConfigurationVo.builder()
        .pollingInterval(pollingInterval)
        .lockAtMostFor(lockAtMostFor)
        .maxRetries(maxRetries)
        .build();
  }
}
