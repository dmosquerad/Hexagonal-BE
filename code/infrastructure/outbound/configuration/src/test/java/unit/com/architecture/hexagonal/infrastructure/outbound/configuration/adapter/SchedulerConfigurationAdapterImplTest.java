package com.architecture.hexagonal.infrastructure.outbound.configuration.adapter;

import com.architecture.hexagonal.domain.databuilder.model.vo.inbox.SchedulerInboxConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.outbox.SchedulerOutboxConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.inbox.SchedulerInboxConfigurationVo;
import com.architecture.hexagonal.domain.model.vo.outbox.SchedulerOutboxConfigurationVo;
import com.architecture.hexagonal.infrastructure.outbound.configuration.config.SchedulerInboxConfig;
import com.architecture.hexagonal.infrastructure.outbound.configuration.config.SchedulerOutboxConfig;
import java.time.Duration;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SchedulerConfigurationAdapterImplTest {

  @Mock private SchedulerOutboxConfig schedulerOutboxConfig;
  @Mock private SchedulerInboxConfig schedulerInboxConfig;
  private SchedulerConfigurationAdapterImpl schedulerConfigurationAdapterImpl;

  @BeforeEach
  void setUp() {
    schedulerConfigurationAdapterImpl =
        new SchedulerConfigurationAdapterImpl(schedulerOutboxConfig, schedulerInboxConfig);
  }

  @Test
  void getOutboxSchedulerShouldReturnConfigurationWhenConfigIsProvided() {
    final SchedulerOutboxConfigurationVo expected =
        SchedulerOutboxConfigurationVoTestDataBuilder.builder()
            .build()
            .schedulerOutboxConfigurationVo();

    Mockito.when(schedulerOutboxConfig.getPollingInterval()).thenReturn(Duration.ofMinutes(1));
    Mockito.when(schedulerOutboxConfig.getLockAtMostFor()).thenReturn(Duration.ofMinutes(10));
    Mockito.when(schedulerOutboxConfig.getMaxRetries()).thenReturn(5);

    final SchedulerOutboxConfigurationVo result =
        schedulerConfigurationAdapterImpl.getOutboxScheduler();

    AssertionsForClassTypes.assertThat(result).usingRecursiveComparison().isEqualTo(expected);

    Mockito.verify(schedulerOutboxConfig).getPollingInterval();
    Mockito.verify(schedulerOutboxConfig).getLockAtMostFor();
    Mockito.verify(schedulerOutboxConfig).getMaxRetries();
  }

  @Test
  void getInboxSchedulerShouldReturnConfigurationWhenConfigIsProvided() {
    final SchedulerInboxConfigurationVo expected =
        SchedulerInboxConfigurationVoTestDataBuilder.builder()
            .build()
            .schedulerInboxConfigurationVo();
    Mockito.when(schedulerInboxConfig.getPollingInterval()).thenReturn(Duration.ofMinutes(1));
    Mockito.when(schedulerInboxConfig.getLockAtMostFor()).thenReturn(Duration.ofMinutes(10));
    Mockito.when(schedulerInboxConfig.getMaxRetries()).thenReturn(5);

    final SchedulerInboxConfigurationVo result =
        schedulerConfigurationAdapterImpl.getInboxScheduler();

    AssertionsForClassTypes.assertThat(result).usingRecursiveComparison().isEqualTo(expected);

    Mockito.verify(schedulerInboxConfig).getPollingInterval();
    Mockito.verify(schedulerInboxConfig).getLockAtMostFor();
    Mockito.verify(schedulerInboxConfig).getMaxRetries();
  }
}
