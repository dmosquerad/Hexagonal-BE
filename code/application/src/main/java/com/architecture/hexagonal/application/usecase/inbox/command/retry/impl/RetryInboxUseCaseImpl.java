package com.architecture.hexagonal.application.usecase.inbox.command.retry.impl;

import com.architecture.hexagonal.application.port.in.transaction.TransactionReadBoundary;
import com.architecture.hexagonal.application.service.inbox.InboxService;
import com.architecture.hexagonal.application.usecase.inbox.command.retry.RetryInboxUseCase;
import com.architecture.hexagonal.domain.annotation.ApplicationUseCase;
import com.architecture.hexagonal.domain.model.entity.inbox.Inbox;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import java.util.List;
import lombok.RequiredArgsConstructor;

@ApplicationUseCase
@RequiredArgsConstructor
public class RetryInboxUseCaseImpl implements RetryInboxUseCase {
  private final TransactionReadBoundary transactionReadBoundary;
  private final InboxService inboxService;

  @Override
  public Void handle() {
    for (final AggregateTypeVo aggregateType : AggregateTypeVo.values()) {
      final List<Inbox> pendingEvents =
          transactionReadBoundary.execute(() -> inboxService.findPending(aggregateType));
      for (final Inbox inbox : pendingEvents) {
        inboxService.process(inbox);
      }
    }
    return null;
  }
}
