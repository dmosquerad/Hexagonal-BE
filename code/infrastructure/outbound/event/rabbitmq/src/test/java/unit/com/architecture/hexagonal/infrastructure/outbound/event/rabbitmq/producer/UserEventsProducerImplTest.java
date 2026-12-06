package com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.producer;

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
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.messaging.Message;

@ExtendWith(MockitoExtension.class)
class UserEventsProducerImplTest {

  @Mock private StreamBridge streamBridge;
  @Spy private PayloadMapper payloadMapper = Mappers.getMapper(PayloadMapper.class);
  @Mock private OutboxRepositoryWritePort outboxRepositoryWritePort;

  private UserEventsProducerImpl userEventsProducerImpl;

  @BeforeEach
  void setUp() {
    userEventsProducerImpl =
        new UserEventsProducerImpl(streamBridge, payloadMapper, outboxRepositoryWritePort);
  }

  @Test
  void publishUserCreatedShouldSendOnBindingDeclaredByContract() {
    final UserCreated event = UserCreatedTestDataBuilder.builder().build().userCreated();
    Mockito.when(
            streamBridge.send(
                Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_CREATED_OUT_0.getBindingName()),
                Mockito.any(Message.class)))
        .thenReturn(true);

    userEventsProducerImpl.publishUserCreated(event);

    Mockito.verify(streamBridge)
        .send(
            Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_CREATED_OUT_0.getBindingName()),
            Mockito.any(Message.class));
    Mockito.verifyNoInteractions(outboxRepositoryWritePort);
  }

  @Test
  void publishUserUpdatedShouldSendOnBindingDeclaredByContract() {
    final UserUpdated event = UserUpdatedTestDataBuilder.builder().build().userUpdated();
    Mockito.when(
            streamBridge.send(
                Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_UPDATED_OUT_0.getBindingName()),
                Mockito.any(Message.class)))
        .thenReturn(true);

    userEventsProducerImpl.publishUserUpdated(event);

    Mockito.verify(streamBridge)
        .send(
            Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_UPDATED_OUT_0.getBindingName()),
            Mockito.any(Message.class));
    Mockito.verifyNoInteractions(outboxRepositoryWritePort);
  }

  @Test
  void publishUserDeletedShouldSendOnBindingDeclaredByContract() {
    final UserDeleted event = UserDeletedTestDataBuilder.builder().build().userDeleted();
    Mockito.when(
            streamBridge.send(
                Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_DELETED_OUT_0.getBindingName()),
                Mockito.any(Message.class)))
        .thenReturn(true);

    userEventsProducerImpl.publishUserDeleted(event);

    Mockito.verify(streamBridge)
        .send(
            Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_DELETED_OUT_0.getBindingName()),
            Mockito.any(Message.class));
    Mockito.verifyNoInteractions(outboxRepositoryWritePort);
  }

  @Test
  void publishUserCreatedShouldSaveOutboxWhenStreamBridgeReturnsFalse() {
    final UserCreated event = UserCreatedTestDataBuilder.builder().build().userCreated();
    Mockito.when(
            streamBridge.send(
                Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_CREATED_OUT_0.getBindingName()),
                Mockito.any(Message.class)))
        .thenReturn(false);

    Assertions.assertThat(userEventsProducerImpl.publishUserCreated(event)).isFalse();

    Mockito.verify(payloadMapper).toPayload(event);
    final ArgumentCaptor<Outbox> outboxCaptor = ArgumentCaptor.forClass(Outbox.class);
    Mockito.verify(outboxRepositoryWritePort).upsertByEventIdentity(outboxCaptor.capture());
    Assertions.assertThat(outboxCaptor.getValue().aggregateId())
        .isEqualTo(event.getUserData().getUserId());
    Assertions.assertThat(outboxCaptor.getValue().action())
        .isEqualTo(ActionType.UserActionType.USER_CREATED.getActionType());
  }

  @Test
  void publishUserCreatedShouldSaveOutboxWhenStreamBridgeThrows() {
    final UserCreated event = UserCreatedTestDataBuilder.builder().build().userCreated();
    Mockito.doThrow(new IllegalStateException("broker unavailable"))
        .when(streamBridge)
        .send(
            Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_CREATED_OUT_0.getBindingName()),
            Mockito.any(Message.class));

    Assertions.assertThat(userEventsProducerImpl.publishUserCreated(event)).isFalse();

    Mockito.verify(payloadMapper).toPayload(event);
    Mockito.verify(outboxRepositoryWritePort).upsertByEventIdentity(Mockito.any(Outbox.class));
  }

  @Test
  void publishUserUpdatedShouldSaveOutboxWhenStreamBridgeReturnsFalse() {
    final UserUpdated event = UserUpdatedTestDataBuilder.builder().build().userUpdated();
    Mockito.when(
            streamBridge.send(
                Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_UPDATED_OUT_0.getBindingName()),
                Mockito.any(Message.class)))
        .thenReturn(false);

    Assertions.assertThat(userEventsProducerImpl.publishUserUpdated(event)).isFalse();

    Mockito.verify(payloadMapper).toPayload(event);
    Mockito.verify(outboxRepositoryWritePort).upsertByEventIdentity(Mockito.any(Outbox.class));
  }

  @Test
  void publishUserUpdatedShouldSaveOutboxWhenStreamBridgeThrows() {
    final UserUpdated event = UserUpdatedTestDataBuilder.builder().build().userUpdated();
    Mockito.doThrow(new IllegalStateException("broker unavailable"))
        .when(streamBridge)
        .send(
            Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_UPDATED_OUT_0.getBindingName()),
            Mockito.any(Message.class));

    Assertions.assertThat(userEventsProducerImpl.publishUserUpdated(event)).isFalse();

    Mockito.verify(payloadMapper).toPayload(event);
    final ArgumentCaptor<Outbox> outboxCaptor = ArgumentCaptor.forClass(Outbox.class);
    Mockito.verify(outboxRepositoryWritePort).upsertByEventIdentity(outboxCaptor.capture());
    Assertions.assertThat(outboxCaptor.getValue().aggregateId())
        .isEqualTo(event.getUserData().getUserId());
    Assertions.assertThat(outboxCaptor.getValue().action())
        .isEqualTo(ActionType.UserActionType.USER_UPDATED.getActionType());
  }

  @Test
  void publishUserDeletedShouldSaveOutboxWhenStreamBridgeReturnsFalse() {
    final UserDeleted event = UserDeletedTestDataBuilder.builder().build().userDeleted();
    Mockito.when(
            streamBridge.send(
                Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_DELETED_OUT_0.getBindingName()),
                Mockito.any(Message.class)))
        .thenReturn(false);

    Assertions.assertThat(userEventsProducerImpl.publishUserDeleted(event)).isFalse();

    Mockito.verify(payloadMapper).toPayload(event);
    Mockito.verify(outboxRepositoryWritePort).upsertByEventIdentity(Mockito.any(Outbox.class));
  }

  @Test
  void publishUserDeletedShouldSaveOutboxWhenStreamBridgeThrows() {
    final UserDeleted event = UserDeletedTestDataBuilder.builder().build().userDeleted();
    Mockito.doThrow(new IllegalStateException("broker unavailable"))
        .when(streamBridge)
        .send(
            Mockito.eq(UserEventsProducerBinding.PUBLISH_USER_DELETED_OUT_0.getBindingName()),
            Mockito.any(Message.class));

    Assertions.assertThat(userEventsProducerImpl.publishUserDeleted(event)).isFalse();

    Mockito.verify(payloadMapper).toPayload(event);
    final ArgumentCaptor<Outbox> outboxCaptor = ArgumentCaptor.forClass(Outbox.class);
    Mockito.verify(outboxRepositoryWritePort).upsertByEventIdentity(outboxCaptor.capture());
    Assertions.assertThat(outboxCaptor.getValue().aggregateId())
        .isEqualTo(event.getUserData().getUserId());
    Assertions.assertThat(outboxCaptor.getValue().action())
        .isEqualTo(ActionType.UserActionType.USER_DELETED.getActionType());
  }
}
