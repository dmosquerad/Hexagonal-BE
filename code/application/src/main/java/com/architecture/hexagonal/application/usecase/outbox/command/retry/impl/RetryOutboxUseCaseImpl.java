package com.architecture.hexagonal.application.usecase.outbox.command.retry.impl;

import com.architecture.hexagonal.application.port.in.command.CommandBus;
import com.architecture.hexagonal.application.service.outbox.impl.OutboxServiceImpl;
import com.architecture.hexagonal.domain.annotation.ApplicationUseCase;
import com.architecture.hexagonal.domain.model.criteria.outbox.OutboxStatusAndAggregateCriteria;
import com.architecture.hexagonal.domain.model.entity.outbox.Outbox;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionReadBoundary;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionWriteBoundary;
import java.util.List;
import lombok.RequiredArgsConstructor;

@ApplicationUseCase
@RequiredArgsConstructor
public class RetryOutboxUseCaseImpl implements CommandBus.WithoutInput<Void> {
  private final TransactionReadBoundary transactionReadBoundary;
  private final TransactionWriteBoundary transactionWriteBoundary;
  private final OutboxServiceImpl outboxServiceImpl;

  @Override
  public Void execute() {
    for (final AggregateTypeVo aggregateType : AggregateTypeVo.values()) {
      final OutboxStatusAndAggregateCriteria criteria =
          OutboxStatusAndAggregateCriteria.builder()
              .aggregateType(aggregateType)
              .status(StatusVo.PENDING)
              .build();
      final List<Outbox> pendingEvents =
          transactionReadBoundary.execute(() -> outboxServiceImpl.find(criteria));

      for (final Outbox outbox : pendingEvents) {
        transactionWriteBoundary.executeWithoutResult(() -> outboxServiceImpl.process(outbox));
      }
    }
    return null;
  }
}
