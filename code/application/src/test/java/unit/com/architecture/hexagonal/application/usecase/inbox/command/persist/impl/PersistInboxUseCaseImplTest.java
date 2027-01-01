package com.architecture.hexagonal.application.usecase.inbox.command.persist.impl;

import com.architecture.hexagonal.application.databuilder.model.command.inbox.RegisterInboxInputTestDataBuilder;
import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionWriteBoundary;
import com.architecture.hexagonal.application.mapper.date.DateVoMapper;
import com.architecture.hexagonal.application.model.command.inbox.RegisterInboxCommand;
import com.architecture.hexagonal.application.model.vo.time.Date;
import com.architecture.hexagonal.application.service.inbox.impl.InboxServiceImpl;
import com.architecture.hexagonal.domain.model.entity.inbox.Inbox;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionWriteBoundary;
import java.time.Instant;
import java.util.List;
import java.util.function.Supplier;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.AdditionalAnswers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PersistInboxUseCaseImplTest {

  @Mock private InboxServiceImpl inboxServiceImpl;

  @Spy
  private TransactionWriteBoundary transactionWriteBoundary = new SpyTransactionWriteBoundary();

  @Spy private DateVoMapper dateVoMapper = Mappers.getMapper(DateVoMapper.class);

  private PersistInboxUseCaseImpl persistInboxUseCaseImpl;

  @BeforeEach
  void setUp() {
    persistInboxUseCaseImpl =
        new PersistInboxUseCaseImpl(transactionWriteBoundary, inboxServiceImpl, dateVoMapper);
  }

  @Test
  void applyShouldSaveInboxIfAbsentWithinWriteBoundary() {
    final RegisterInboxCommand command =
        RegisterInboxInputTestDataBuilder.builder()
            .createdAt(Date.builder().date(Instant.parse("2026-01-02T00:00:00Z")).zone("Z").build())
            .build()
            .registerInboxInput();

    Mockito.when(inboxServiceImpl.save(Mockito.any(Inbox.class)))
        .thenAnswer(AdditionalAnswers.returnsFirstArg());

    final Inbox result = persistInboxUseCaseImpl.execute(command);

    final ArgumentCaptor<Inbox> inboxCaptor = ArgumentCaptor.forClass(Inbox.class);
    Mockito.verify(inboxServiceImpl).save(inboxCaptor.capture());
    final Inbox savedInbox = inboxCaptor.getValue();

    AssertionsForClassTypes.assertThat(result).isSameAs(savedInbox);
    final ArgumentCaptor<Date> dates = ArgumentCaptor.forClass(Date.class);
    Mockito.verify(dateVoMapper, Mockito.times(2)).toDateVo(dates.capture());
    AssertionsForClassTypes.assertThat(dates.getAllValues())
        .isEqualTo(List.of(command.messageHeader().messageDate(), command.createdAt()));
    Mockito.verify(transactionWriteBoundary).execute(Mockito.<Supplier<Inbox>>any());
  }
}
