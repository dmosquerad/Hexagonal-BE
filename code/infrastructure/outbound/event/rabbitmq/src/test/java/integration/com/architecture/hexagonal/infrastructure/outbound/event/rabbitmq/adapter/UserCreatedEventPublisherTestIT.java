package com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.adapter;

import com.architecture.hexagonal.contract.outbound.event.rabbitmq.model.MessageHeader;
import com.architecture.hexagonal.contract.outbound.event.rabbitmq.model.UserCreated;
import com.architecture.hexagonal.contract.outbound.event.rabbitmq.model.UserData;
import com.architecture.hexagonal.domain.model.event.user.UserCreatedEvent;
import com.architecture.hexagonal.domain.databuilder.model.event.user.UserCreatedEventTestDataBuilder;
import com.architecture.hexagonal.contract.outbound.event.rabbitmq.naming.router.UserEventsProducerBinding;
import com.architecture.hexagonal.domain.model.entity.outbox.Outbox;
import com.architecture.hexagonal.domain.model.vo.payload.ActionType;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.MessageHeaderVo;
import com.architecture.hexagonal.domain.model.vo.payload.PayloadVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.domain.model.vo.time.factory.DateVoFactory;
import com.architecture.hexagonal.domain.port.out.repository.outbox.OutboxRepositoryWritePort;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.config.TestApplication;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.sender.CircuitBreakingRabbitMqMessageSender;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.messaging.Message;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
@ContextConfiguration(classes = TestApplication.class)
class UserCreatedEventPublisherTestIT {

  @Autowired private UserCreatedEventPublisher userCreatedEventHandler;
  @Autowired private TransactionTemplate transactionTemplate;
  @MockitoBean private StreamBridge streamBridge;
  @MockitoBean private OutboxRepositoryWritePort outboxRepositoryWritePort;
  @MockitoSpyBean private CircuitBreakingRabbitMqMessageSender messageSender;

  @Test
  void createdHandlerShouldPublishUserCreatedMessageAfterCommit() {
    final UserCreatedEvent event =
        UserCreatedEventTestDataBuilder.builder()
            .userId(UUID.fromString("f47ac10b-58cc-4372-a567-0e02b2c3d479"))
            .build()
            .userCreatedEvent();
    Mockito.when(
            streamBridge.send(
                Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_CREATED_OUT_0.getBindingName()),
                Mockito.any(Message.class)))
        .thenReturn(true);

    transactionTemplate.execute(
        status -> {
          userCreatedEventHandler.publish(event);
          Mockito.verify(streamBridge, Mockito.never())
              .send(Mockito.anyString(), Mockito.any(Message.class));
          return null;
        });

    Mockito.verify(streamBridge)
        .send(
            Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_CREATED_OUT_0.getBindingName()),
            Mockito.any(Message.class));
    Mockito.verifyNoInteractions(outboxRepositoryWritePort);
  }

  @Test
  void createdHandlerShouldNotPublishAfterRollback() {
    final UserCreatedEvent event =
        UserCreatedEventTestDataBuilder.builder().build().userCreatedEvent();

    transactionTemplate.execute(
        status -> {
          userCreatedEventHandler.publish(event);
          status.setRollbackOnly();
          return null;
        });

    Mockito.verify(streamBridge, Mockito.never())
        .send(Mockito.anyString(), Mockito.any(Message.class));
    Mockito.verifyNoInteractions(outboxRepositoryWritePort);
  }

  @Test
  void createdHandlerShouldPersistCompleteOutboxWhenSendFails() {
    final UserCreatedEvent event =
        UserCreatedEventTestDataBuilder.builder().build().userCreatedEvent();
    Mockito.doReturn(false)
        .when(messageSender)
        .send(
            Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_CREATED_OUT_0.getBindingName()),
            Mockito.any(UserCreated.class));

    transactionTemplate.execute(
        status -> {
          userCreatedEventHandler.publish(event);
          return null;
        });

    final ArgumentCaptor<UserCreated> messageCaptor = ArgumentCaptor.forClass(UserCreated.class);
    Mockito.verify(messageSender)
        .send(
            Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_CREATED_OUT_0.getBindingName()),
            messageCaptor.capture());
    final UserData userData = messageCaptor.getValue().getUserData();
    final MessageHeader messageHeader = messageCaptor.getValue().getMessageHeader();
    final Outbox expected =
        Outbox.builder()
            .aggregateType(AggregateTypeVo.USER)
            .aggregateId(userData.getUserId())
            .action(ActionType.UserActionType.USER_CREATED.getActionType())
            .payload(
                PayloadVo.builder()
                    .messageHeader(
                        MessageHeaderVo.builder()
                            .messageId(UUID.fromString(messageHeader.getMessageId()))
                            .messageDate(DateVoFactory.from(messageHeader.getMessageDate()))
                            .build())
                    .data(userData)
                    .build())
            .status(StatusVo.PENDING)
            .createdAt(DateVoFactory.from(messageHeader.getMessageDate()))
            .build();

    final ArgumentCaptor<Outbox> outboxCaptor = ArgumentCaptor.forClass(Outbox.class);
    Mockito.verify(outboxRepositoryWritePort).upsertByEventIdentity(outboxCaptor.capture());
    Assertions.assertThat(outboxCaptor.getValue())
        .usingRecursiveComparison()
        .isEqualTo(expected);
  }
}
