package com.architecture.hexagonal.application.usecase.inbox.command.persist.impl;

import com.architecture.hexagonal.application.mapper.date.DateVoMapper;
import com.architecture.hexagonal.application.model.command.inbox.RegisterInboxCommand;
import com.architecture.hexagonal.application.port.in.transaction.TransactionWriteBoundary;
import com.architecture.hexagonal.application.service.inbox.InboxService;
import com.architecture.hexagonal.application.usecase.inbox.command.persist.PersistInboxUseCase;
import com.architecture.hexagonal.domain.annotation.ApplicationUseCase;
import com.architecture.hexagonal.domain.model.entity.inbox.Inbox;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.MessageHeaderVo;
import com.architecture.hexagonal.domain.model.vo.payload.PayloadVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@ApplicationUseCase
@RequiredArgsConstructor
public class PersistInboxUseCaseImpl implements PersistInboxUseCase {
  private final TransactionWriteBoundary transactionWriteBoundary;
  private final InboxService inboxService;

  @Override
  public Inbox handle(final @NonNull RegisterInboxCommand command) {
    final Inbox inbox =
        Inbox.builder()
            .payload(
                PayloadVo.builder()
                    .messageHeader(
                        MessageHeaderVo.builder()
                            .messageId(command.messageHeader().messageId())
                            .messageDate(
                                DateVoMapper.INSTANCE.toDateVo(
                                    command.messageHeader().messageDate()))
                            .build())
                    .data(command.data())
                    .build())
            .aggregateType(AggregateTypeVo.valueOf(command.aggregateType()))
            .aggregateId(command.aggregateId())
            .action(command.action())
            .status(StatusVo.PENDING)
            .createdAt(DateVoMapper.INSTANCE.toDateVo(command.createdAt()))
            .build();

    return transactionWriteBoundary.execute(() -> inboxService.save(inbox));
  }
}
