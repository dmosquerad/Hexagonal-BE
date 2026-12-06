package com.architecture.hexagonal.application.usecase.inbox.command.persist.impl;

import com.architecture.hexagonal.application.mapper.date.DateVoMapper;
import com.architecture.hexagonal.application.model.command.inbox.RegisterInboxCommand;
import com.architecture.hexagonal.application.port.in.command.CommandBus;
import com.architecture.hexagonal.application.service.inbox.impl.InboxServiceImpl;
import com.architecture.hexagonal.domain.annotation.ApplicationUseCase;
import com.architecture.hexagonal.domain.model.entity.inbox.Inbox;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.MessageHeaderVo;
import com.architecture.hexagonal.domain.model.vo.payload.PayloadVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionWriteBoundary;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@ApplicationUseCase
@RequiredArgsConstructor
public class PersistInboxUseCaseImpl implements CommandBus<RegisterInboxCommand, Inbox> {
  private final TransactionWriteBoundary transactionWriteBoundary;
  private final InboxServiceImpl inboxServiceImpl;

  @Override
  public Inbox execute(final @NonNull RegisterInboxCommand command) {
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

    return transactionWriteBoundary.execute(() -> inboxServiceImpl.save(inbox));
  }
}
