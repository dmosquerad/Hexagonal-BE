package com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.adapter;

import com.architecture.hexagonal.contract.outbound.event.rabbitmq.model.UserCreated;
import com.architecture.hexagonal.contract.outbound.event.rabbitmq.model.UserDeleted;
import com.architecture.hexagonal.contract.outbound.event.rabbitmq.model.UserUpdated;
import com.architecture.hexagonal.contract.outbound.event.rabbitmq.naming.router.UserEventsProducerBinding;
import com.architecture.hexagonal.domain.model.entity.outbox.Outbox;
import com.architecture.hexagonal.domain.model.vo.payload.ActionType;
import com.architecture.hexagonal.domain.port.out.repository.outbox.OutboxRepositoryWritePort;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.databuilder.message.UserCreatedTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.databuilder.message.UserDeletedTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.databuilder.message.UserUpdatedTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.mapper.user.PayloadMapper;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.mapper.user.UserEventMessageMapper;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.sender.CircuitBreakingRabbitMqMessageSender;
import java.time.Clock;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
class UserEventDeliveryTest {

  @Mock private CircuitBreakingRabbitMqMessageSender messageSender;
  @Spy private PayloadMapper payloadMapper = Mappers.getMapper(PayloadMapper.class);
  @Mock private OutboxRepositoryWritePort outboxRepositoryWritePort;
  @Mock private ApplicationEventPublisher applicationEventPublisher;
  @Mock private UserEventMessageMapper userEventMessageMapper;
  @Mock private Clock clock;

  private UserCreatedEventPublisher createdPublisher;
  private UserUpdatedEventPublisher updatedPublisher;
  private UserDeletedEventPublisher deletedPublisher;

  @BeforeEach
  void setUp() {
    createdPublisher =
        new UserCreatedEventPublisher(
            applicationEventPublisher,
            userEventMessageMapper,
            clock,
            messageSender,
            payloadMapper,
            outboxRepositoryWritePort);
    updatedPublisher =
        new UserUpdatedEventPublisher(
            applicationEventPublisher,
            userEventMessageMapper,
            clock,
            messageSender,
            payloadMapper,
            outboxRepositoryWritePort);
    deletedPublisher =
        new UserDeletedEventPublisher(
            applicationEventPublisher,
            userEventMessageMapper,
            clock,
            messageSender,
            payloadMapper,
            outboxRepositoryWritePort);
  }

  @Test
  void publishUserCreatedShouldSendOnBindingDeclaredByContract() {
    final UserCreated event = UserCreatedTestDataBuilder.builder().build().userCreated();
    Mockito.when(
            messageSender.send(
                Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_CREATED_OUT_0.getBindingName()),
                Mockito.eq(event)))
        .thenReturn(true);

    createdPublisher.publishUserCreated(event);

    Mockito.verify(messageSender)
        .send(
            Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_CREATED_OUT_0.getBindingName()),
            Mockito.eq(event));
    Mockito.verifyNoInteractions(outboxRepositoryWritePort);
  }

  @Test
  void publishUserUpdatedShouldSendOnBindingDeclaredByContract() {
    final UserUpdated event = UserUpdatedTestDataBuilder.builder().build().userUpdated();
    Mockito.when(
            messageSender.send(
                Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_UPDATED_OUT_0.getBindingName()),
                Mockito.eq(event)))
        .thenReturn(true);

    updatedPublisher.publishUserUpdated(event);

    Mockito.verify(messageSender)
        .send(
            Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_UPDATED_OUT_0.getBindingName()),
            Mockito.eq(event));
    Mockito.verifyNoInteractions(outboxRepositoryWritePort);
  }

  @Test
  void publishUserDeletedShouldSendOnBindingDeclaredByContract() {
    final UserDeleted event = UserDeletedTestDataBuilder.builder().build().userDeleted();
    Mockito.when(
            messageSender.send(
                Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_DELETED_OUT_0.getBindingName()),
                Mockito.eq(event)))
        .thenReturn(true);

    deletedPublisher.publishUserDeleted(event);

    Mockito.verify(messageSender)
        .send(
            Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_DELETED_OUT_0.getBindingName()),
            Mockito.eq(event));
    Mockito.verifyNoInteractions(outboxRepositoryWritePort);
  }

  @Test
  void publishUserCreatedShouldSaveOutboxWhenSenderReturnsFalse() {
    final UserCreated event = UserCreatedTestDataBuilder.builder().build().userCreated();
    Mockito.when(
            messageSender.send(
                Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_CREATED_OUT_0.getBindingName()),
                Mockito.eq(event)))
        .thenReturn(false);

    Assertions.assertThat(createdPublisher.publishUserCreated(event)).isFalse();

    Mockito.verify(payloadMapper).toPayload(event);
    final ArgumentCaptor<Outbox> outboxCaptor = ArgumentCaptor.forClass(Outbox.class);
    Mockito.verify(outboxRepositoryWritePort).upsertByEventIdentity(outboxCaptor.capture());
    Assertions.assertThat(outboxCaptor.getValue().aggregateId())
        .isEqualTo(event.getUserData().getUserId());
    Assertions.assertThat(outboxCaptor.getValue().action())
        .isEqualTo(ActionType.UserActionType.USER_CREATED.getActionType());
  }

  @Test
  void publishUserUpdatedShouldSaveOutboxWhenSenderReturnsFalse() {
    final UserUpdated event = UserUpdatedTestDataBuilder.builder().build().userUpdated();
    Mockito.when(
            messageSender.send(
                Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_UPDATED_OUT_0.getBindingName()),
                Mockito.eq(event)))
        .thenReturn(false);

    Assertions.assertThat(updatedPublisher.publishUserUpdated(event)).isFalse();

    Mockito.verify(payloadMapper).toPayload(event);
    final ArgumentCaptor<Outbox> outboxCaptor = ArgumentCaptor.forClass(Outbox.class);
    Mockito.verify(outboxRepositoryWritePort).upsertByEventIdentity(outboxCaptor.capture());
    Assertions.assertThat(outboxCaptor.getValue().aggregateId())
        .isEqualTo(event.getUserData().getUserId());
    Assertions.assertThat(outboxCaptor.getValue().action())
        .isEqualTo(ActionType.UserActionType.USER_UPDATED.getActionType());
  }

  @Test
  void publishUserDeletedShouldSaveOutboxWhenSenderReturnsFalse() {
    final UserDeleted event = UserDeletedTestDataBuilder.builder().build().userDeleted();
    Mockito.when(
            messageSender.send(
                Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_DELETED_OUT_0.getBindingName()),
                Mockito.eq(event)))
        .thenReturn(false);

    Assertions.assertThat(deletedPublisher.publishUserDeleted(event)).isFalse();

    Mockito.verify(payloadMapper).toPayload(event);
    final ArgumentCaptor<Outbox> outboxCaptor = ArgumentCaptor.forClass(Outbox.class);
    Mockito.verify(outboxRepositoryWritePort).upsertByEventIdentity(outboxCaptor.capture());
    Assertions.assertThat(outboxCaptor.getValue().aggregateId())
        .isEqualTo(event.getUserData().getUserId());
    Assertions.assertThat(outboxCaptor.getValue().action())
        .isEqualTo(ActionType.UserActionType.USER_DELETED.getActionType());
  }
}
