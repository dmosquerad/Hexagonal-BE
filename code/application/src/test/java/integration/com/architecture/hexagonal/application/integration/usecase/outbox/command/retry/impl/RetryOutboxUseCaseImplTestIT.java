package com.architecture.hexagonal.application.integration.usecase.outbox.command.retry.impl;

import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionReadBoundary;
import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionWriteBoundary;
import com.architecture.hexagonal.application.usecase.outbox.command.retry.impl.RetryOutboxUseCaseImpl;
import com.architecture.hexagonal.domain.port.out.configuration.SchedulerConfigurationPort;
import com.architecture.hexagonal.domain.port.out.repository.outbox.OutboxRepositoryReadPort;
import com.architecture.hexagonal.domain.port.out.repository.outbox.OutboxRepositoryWritePort;
import com.architecture.hexagonal.domain.port.out.outbox.OutboxProcess;
import com.architecture.hexagonal.domain.model.criteria.outbox.OutboxStatusAndAggregateCriteria;
import com.architecture.hexagonal.application.service.outbox.impl.OutboxServiceImpl;
import com.architecture.hexagonal.domain.databuilder.model.entity.outbox.OutboxTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.outbox.SchedulerOutboxConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.outbox.Outbox;
import com.architecture.hexagonal.domain.databuilder.model.vo.time.TestTime;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.domain.model.vo.time.factory.DateVoFactory;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.AdditionalAnswers;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig(
    {RetryOutboxUseCaseImpl.class, OutboxServiceImpl.class, SpyTransactionReadBoundary.class,
      SpyTransactionWriteBoundary.class})
class RetryOutboxUseCaseImplTestIT {
  @MockitoBean private OutboxRepositoryReadPort outboxRepositoryReadPort;
  @MockitoBean private OutboxRepositoryWritePort outboxRepositoryWritePort;
  @MockitoBean private OutboxProcess outboxProcess;
  @MockitoBean private SchedulerConfigurationPort schedulerConfigurationPort;

  @MockitoSpyBean private SpyTransactionReadBoundary transactionReadBoundary;
  @MockitoSpyBean private SpyTransactionWriteBoundary transactionWriteBoundary;
  @Autowired private RetryOutboxUseCaseImpl retryOutboxUseCaseImpl;

  private MockedStatic<Instant> instantMock;

  @BeforeEach
  void setUp() {
    instantMock = Mockito.mockStatic(Instant.class, Mockito.CALLS_REAL_METHODS);
  }

  @AfterEach
  void tearDown() {
    instantMock.close();
  }

  @Test
  void getShouldProcessPendingEventsWhenAggregateIdsAreUnique() {
    final Outbox outbox = OutboxTestDataBuilder.builder().build().outbox();
    final Outbox processingOutbox =
        outbox.toBuilder()
            .status(StatusVo.PROCESSING)
            .retryCount(1)
            .processedAt(DateVoFactory.from(TestTime.FIXED_INSTANT))
            .build();
    final Outbox publishedOutbox =
        processingOutbox.toBuilder().status(StatusVo.PROCESSED).build();
    Mockito.when(schedulerConfigurationPort.getOutboxScheduler())
        .thenReturn(
            SchedulerOutboxConfigurationVoTestDataBuilder.builder()
                .build()
                .schedulerOutboxConfigurationVo());
    Mockito.when(
            outboxRepositoryWritePort.upsertByEventIdentity(
                ArgumentMatchers.any(Outbox.class)))
        .thenAnswer(AdditionalAnswers.returnsFirstArg());
    Mockito.when(
            outboxRepositoryWritePort.claimPendingForProcessing(
                ArgumentMatchers.any(Outbox.class)))
        .thenAnswer(AdditionalAnswers.answer((Outbox event) -> Optional.of(event)));
    Mockito.when(
            outboxRepositoryReadPort.findByStatusAndAggregateType(ArgumentMatchers.any()))
        .thenAnswer(
            AdditionalAnswers.answer(
                (OutboxStatusAndAggregateCriteria criteria) ->
                    criteria.aggregateType() == outbox.aggregateType()
                        ? List.of(outbox)
                        : List.of()));

    instantMock.when(Instant::now).thenReturn(TestTime.FIXED_INSTANT);
    retryOutboxUseCaseImpl.execute();

    Mockito.verify(
            transactionReadBoundary,
            Mockito.times(AggregateTypeVo.values().length))
        .execute(ArgumentMatchers.any());
    Mockito.verify(transactionWriteBoundary)
        .executeWithoutResult(ArgumentMatchers.any(Runnable.class));
    Mockito.verify(
            outboxRepositoryReadPort,
            Mockito.times(AggregateTypeVo.values().length))
        .findByStatusAndAggregateType(
            ArgumentMatchers.any(OutboxStatusAndAggregateCriteria.class));
    Mockito.verify(outboxProcess).process(processingOutbox);
    Mockito.verify(outboxRepositoryWritePort).claimPendingForProcessing(processingOutbox);
    Mockito.verify(outboxRepositoryWritePort)
        .upsertByEventIdentity(publishedOutbox);
  }

  @Test
  void getShouldSkipAlreadyClaimedPendingOutboxEvent() {
    final Outbox outbox = OutboxTestDataBuilder.builder().build().outbox();
    final Outbox duplicateOutbox =
        OutboxTestDataBuilder.builder().build().outbox();
    final Set<UUID> claimedEventIds = new HashSet<>();
    Mockito.when(schedulerConfigurationPort.getOutboxScheduler())
        .thenReturn(
            SchedulerOutboxConfigurationVoTestDataBuilder.builder()
                .build()
                .schedulerOutboxConfigurationVo());
    Mockito.when(
            outboxRepositoryWritePort.upsertByEventIdentity(
                ArgumentMatchers.any(Outbox.class)))
        .thenAnswer(AdditionalAnswers.returnsFirstArg());
    Mockito.when(
            outboxRepositoryReadPort.findByStatusAndAggregateType(ArgumentMatchers.any()))
        .thenAnswer(
            AdditionalAnswers.answer(
                (OutboxStatusAndAggregateCriteria criteria) ->
                    criteria.aggregateType() == outbox.aggregateType()
                        ? List.of(outbox, duplicateOutbox)
                        : List.of()));
    Mockito.when(
            outboxRepositoryWritePort.claimPendingForProcessing(
                ArgumentMatchers.any(Outbox.class)))
        .thenAnswer(
            AdditionalAnswers.answer(
                (Outbox candidate) ->
                    claimedEventIds.add(candidate.outboxId())
                        ? Optional.of(candidate)
                        : Optional.empty()));

    instantMock.when(Instant::now).thenReturn(TestTime.FIXED_INSTANT);
    retryOutboxUseCaseImpl.execute();

    Mockito.verify(
            transactionReadBoundary,
            Mockito.times(AggregateTypeVo.values().length))
        .execute(ArgumentMatchers.any());
    Mockito.verify(transactionWriteBoundary, Mockito.times(2))
        .executeWithoutResult(ArgumentMatchers.any(Runnable.class));
    Mockito.verify(outboxProcess)
        .process(ArgumentMatchers.argThat(candidate -> candidate.status() == StatusVo.PROCESSING));
    Mockito.verify(outboxRepositoryWritePort, Mockito.times(2))
        .claimPendingForProcessing(ArgumentMatchers.any(Outbox.class));
  }
}
