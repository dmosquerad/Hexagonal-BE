package com.architecture.hexagonal.application.integration.usecase.inbox.command.persist.impl;

import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionWriteBoundary;
import com.architecture.hexagonal.application.databuilder.model.command.inbox.RegisterInboxInputTestDataBuilder;
import com.architecture.hexagonal.application.mapper.date.DateVoMapperImpl;
import com.architecture.hexagonal.application.mapper.date.DateVoMapper;
import com.architecture.hexagonal.application.usecase.inbox.command.persist.impl.PersistInboxUseCaseImpl;
import com.architecture.hexagonal.domain.port.out.inbox.InboxProcess;
import com.architecture.hexagonal.domain.port.out.repository.inbox.InboxRepositoryReadPort;
import com.architecture.hexagonal.domain.port.out.repository.inbox.InboxRepositoryWritePort;
import com.architecture.hexagonal.domain.port.out.configuration.SchedulerConfigurationPort;
import com.architecture.hexagonal.application.service.inbox.impl.InboxServiceImpl;
import com.architecture.hexagonal.application.model.command.inbox.RegisterInboxCommand;
import com.architecture.hexagonal.application.model.vo.time.Date;
import com.architecture.hexagonal.domain.databuilder.model.vo.time.DateVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.inbox.Inbox;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.MessageHeaderVo;
import com.architecture.hexagonal.domain.model.vo.payload.PayloadVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import java.util.function.Supplier;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.AdditionalAnswers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig(
    {PersistInboxUseCaseImpl.class, InboxServiceImpl.class, DateVoMapperImpl.class,
      SpyTransactionWriteBoundary.class})
class PersistInboxUseCaseImplTestIT {

  @MockitoBean private InboxRepositoryReadPort inboxRepositoryReadPort;
  @MockitoBean private InboxRepositoryWritePort inboxRepositoryWritePort;
  @MockitoBean private InboxProcess inboxProcess;
  @MockitoBean private SchedulerConfigurationPort schedulerConfigurationPort;
  @MockitoSpyBean private SpyTransactionWriteBoundary transactionWriteBoundary;
  @MockitoSpyBean private DateVoMapper dateVoMapper;
  @Autowired private PersistInboxUseCaseImpl persistInboxUseCaseImpl;

  @Test
  void applyShouldSaveInboxWithinWriteTransaction() {
    final RegisterInboxCommand command =
        RegisterInboxInputTestDataBuilder.builder().build().registerInboxInput();
    final Inbox expectedInbox =
        Inbox.builder()
            .payload(
                PayloadVo.builder()
                    .messageHeader(
                        MessageHeaderVo.builder()
                            .messageId(command.messageHeader().messageId())
                            .messageDate(DateVoTestDataBuilder.builder().build().dateVo())
                            .build())
                    .data(command.data())
                    .build())
            .aggregateType(AggregateTypeVo.valueOf(command.aggregateType()))
            .aggregateId(command.aggregateId())
            .action(command.action())
            .status(StatusVo.PENDING)
            .createdAt(DateVoTestDataBuilder.builder().build().dateVo())
            .build();
    Mockito.when(inboxRepositoryWritePort.save(Mockito.any(Inbox.class)))
        .thenAnswer(AdditionalAnswers.returnsFirstArg());

    final Inbox result = persistInboxUseCaseImpl.execute(command);

    final ArgumentCaptor<Inbox> inboxCaptor = ArgumentCaptor.forClass(Inbox.class);
    Mockito.verify(inboxRepositoryWritePort).save(inboxCaptor.capture());
    final Inbox savedInbox = inboxCaptor.getValue();
    Assertions.assertThat(result).isSameAs(savedInbox);
    Assertions.assertThat(savedInbox)
        .usingRecursiveComparison()
        .isEqualTo(expectedInbox);
    final ArgumentCaptor<Date> dates = ArgumentCaptor.forClass(Date.class);
    Mockito.verify(dateVoMapper, Mockito.times(2)).toDateVo(dates.capture());
    Assertions.assertThat(dates.getAllValues())
        .containsExactly(command.messageHeader().messageDate(), command.createdAt());
    Mockito.verify(transactionWriteBoundary).execute(Mockito.<Supplier<Inbox>>any());
  }
}
