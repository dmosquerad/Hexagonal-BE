package com.architecture.hexagonal.application.usecase.outbox.command.retry.impl;

import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionReadBoundary;
import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionWriteBoundary;
import com.architecture.hexagonal.application.service.outbox.impl.OutboxServiceImpl;
import com.architecture.hexagonal.domain.databuilder.model.entity.outbox.OutboxTestDataBuilder;
import com.architecture.hexagonal.domain.model.criteria.outbox.OutboxStatusAndAggregateCriteria;
import com.architecture.hexagonal.domain.model.entity.outbox.Outbox;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionReadBoundary;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionWriteBoundary;
import java.util.List;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RetryOutboxUseCaseImplTest {

  @Mock private OutboxServiceImpl outboxServiceImpl;

  @Spy private TransactionReadBoundary transactionReadBoundary = new SpyTransactionReadBoundary();

  @Spy
  private TransactionWriteBoundary transactionWriteBoundary = new SpyTransactionWriteBoundary();

  private RetryOutboxUseCaseImpl retryOutboxUseCaseImpl;

  @BeforeEach
  void setUp() {
    retryOutboxUseCaseImpl =
        new RetryOutboxUseCaseImpl(
            transactionReadBoundary, transactionWriteBoundary, outboxServiceImpl);
  }

  @Test
  void getShouldProcessPendingEventsForEachAggregateType() {
    final int aggregateTypes = AggregateTypeVo.values().length;
    final Outbox outbox = OutboxTestDataBuilder.builder().build().outbox();
    Mockito.when(outboxServiceImpl.find(Mockito.any(OutboxStatusAndAggregateCriteria.class)))
        .thenReturn(List.of(outbox));

    final Void result = retryOutboxUseCaseImpl.execute();

    AssertionsForClassTypes.assertThat(result).isNull();
    Mockito.verify(outboxServiceImpl, Mockito.times(aggregateTypes))
        .find(Mockito.any(OutboxStatusAndAggregateCriteria.class));
    Mockito.verify(transactionReadBoundary, Mockito.times(aggregateTypes)).execute(Mockito.any());
    Mockito.verify(outboxServiceImpl, Mockito.times(aggregateTypes)).process(outbox);
    Mockito.verify(transactionWriteBoundary, Mockito.times(aggregateTypes))
        .executeWithoutResult(Mockito.any(Runnable.class));
  }
}
