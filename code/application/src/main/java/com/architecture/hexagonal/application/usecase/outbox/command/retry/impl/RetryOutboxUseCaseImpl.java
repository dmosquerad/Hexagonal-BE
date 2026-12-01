package com.architecture.hexagonal.application.usecase.outbox.command.retry.impl;

import com.architecture.hexagonal.application.port.in.transaction.TransactionReadBoundary;
import com.architecture.hexagonal.application.port.in.transaction.TransactionWriteBoundary;
import com.architecture.hexagonal.application.service.outbox.OutboxService;
import com.architecture.hexagonal.application.usecase.outbox.command.retry.RetryOutboxUseCase;
import com.architecture.hexagonal.domain.annotation.ApplicationUseCase;
import com.architecture.hexagonal.domain.model.criteria.outbox.OutboxStatusAndAggregateCriteria;
import com.architecture.hexagonal.domain.model.entity.outbox.Outbox;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import java.util.List;
import lombok.RequiredArgsConstructor;

@ApplicationUseCase
@RequiredArgsConstructor
public class RetryOutboxUseCaseImpl implements RetryOutboxUseCase {
  private final TransactionReadBoundary transactionReadBoundary;
  private final TransactionWriteBoundary transactionWriteBoundary;
  private final OutboxService outboxService;

  @Override
  public Void handle() {
    for (final AggregateTypeVo aggregateType : AggregateTypeVo.values()) {
      final OutboxStatusAndAggregateCriteria criteria =
          OutboxStatusAndAggregateCriteria.builder()
              .aggregateType(aggregateType)
              .status(StatusVo.PENDING)
              .build();
      final List<Outbox> pendingEvents =
          transactionReadBoundary.execute(() -> outboxService.find(criteria));

      for (final Outbox outbox : pendingEvents) {
        transactionWriteBoundary.executeWithoutResult(() -> outboxService.process(outbox));
      }
    }
    return null;
  }
}
