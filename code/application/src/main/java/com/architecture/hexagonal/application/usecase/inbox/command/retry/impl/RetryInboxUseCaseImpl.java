package com.architecture.hexagonal.application.usecase.inbox.command.retry.impl;

import com.architecture.hexagonal.application.port.in.command.CommandBus;
import com.architecture.hexagonal.application.service.inbox.impl.InboxServiceImpl;
import com.architecture.hexagonal.domain.annotation.ApplicationUseCase;
import com.architecture.hexagonal.domain.model.entity.inbox.Inbox;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionReadBoundary;
import java.util.List;
import lombok.RequiredArgsConstructor;

@ApplicationUseCase
@RequiredArgsConstructor
public class RetryInboxUseCaseImpl implements CommandBus.WithoutInput<Void> {
  private final TransactionReadBoundary transactionReadBoundary;
  private final InboxServiceImpl inboxServiceImpl;

  @Override
  public Void execute() {
    for (final AggregateTypeVo aggregateType : AggregateTypeVo.values()) {
      final List<Inbox> pendingEvents =
          transactionReadBoundary.execute(() -> inboxServiceImpl.findPending(aggregateType));
      for (final Inbox inbox : pendingEvents) {
        inboxServiceImpl.process(inbox);
      }
    }
    return null;
  }
}
