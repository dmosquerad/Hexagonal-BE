package com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.consumer.user.impl;

import com.architecture.hexagonal.application.exception.IdempotencyInProgressException;
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencyServiceImpl;
import com.architecture.hexagonal.application.usecase.idempotency.execute.impl.ExecuteIdempotentAsynchronousUseCaseImpl;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.client.consumer.UserEventsConsumer;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserCreatedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserDeletedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserUpdatedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.naming.router.UserMessageConsumerBinding;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.adapter.user.impl.UserKafkaConsumerAdapterImpl;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.databuilder.message.UserCreatedPayloadTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.databuilder.message.UserDeletedPayloadTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.databuilder.message.UserUpdatedPayloadTestDataBuilder;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserKafkaConsumerImplTest {

  static final UUID EVENT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

  @Mock UserKafkaConsumerAdapterImpl userKafkaConsumerAdapterImpl;
  @Mock IdempotencyServiceImpl idempotencyServiceImpl;
  ExecuteIdempotentAsynchronousUseCaseImpl executeIdempotentAsynchronousUseCaseImpl;
  UserKafkaConsumerImpl userKafkaConsumerImpl;

  @BeforeEach
  void setUp() {
    executeIdempotentAsynchronousUseCaseImpl =
        new ExecuteIdempotentAsynchronousUseCaseImpl(idempotencyServiceImpl);
    userKafkaConsumerImpl =
        new UserKafkaConsumerImpl(
            userKafkaConsumerAdapterImpl, executeIdempotentAsynchronousUseCaseImpl);
  }

  @Test
  void listenUserCreatedShouldDelegateToAdapter() {
    final UserCreatedPayload payload =
        UserCreatedPayloadTestDataBuilder.builder().build().userCreatedPayload();
    final String eventType = UserMessageConsumerBinding.USER_CREATE_EVENT.getBindingName();
    final UUID idempotencyId = payload.getMessageHeader().getIdempotencyId();
    Mockito.when(idempotencyServiceImpl.claim(idempotencyId))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    userKafkaConsumerImpl.listenUserCreated(
        payload, UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS, eventType, EVENT_ID, "1");

    Mockito.verify(userKafkaConsumerAdapterImpl).listenUserCreated(payload);
    Mockito.verify(idempotencyServiceImpl).complete(idempotencyId);
  }

  @Test
  void listenUserUpdatedShouldDelegateToAdapter() {
    final UserUpdatedPayload payload =
        UserUpdatedPayloadTestDataBuilder.builder().build().userUpdatedPayload();
    final String eventType = UserMessageConsumerBinding.USER_UPDATE_EVENT.getBindingName();
    final UUID receivedKey = payload.getData_().getUserId();
    final UUID idempotencyId = payload.getMessageHeader().getIdempotencyId();
    Mockito.when(idempotencyServiceImpl.claim(idempotencyId))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    userKafkaConsumerImpl.listenUserUpdated(
        payload,
        UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS,
        receivedKey,
        eventType,
        EVENT_ID,
        "1");

    Mockito.verify(userKafkaConsumerAdapterImpl).listenUserUpdated(payload);
    Mockito.verify(idempotencyServiceImpl).complete(idempotencyId);
  }

  @Test
  void listenUserDeletedShouldDelegateToAdapter() {
    final UserDeletedPayload payload =
        UserDeletedPayloadTestDataBuilder.builder().build().userDeletedPayload();
    final String eventType = UserMessageConsumerBinding.USER_DELETE_EVENT.getBindingName();
    final UUID receivedKey = payload.getData_().getUserId();
    final UUID idempotencyId = payload.getMessageHeader().getIdempotencyId();
    Mockito.when(idempotencyServiceImpl.claim(idempotencyId))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    userKafkaConsumerImpl.listenUserDeleted(
        payload,
        UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS,
        receivedKey,
        eventType,
        EVENT_ID,
        "1");

    Mockito.verify(userKafkaConsumerAdapterImpl).listenUserDeleted(payload);
    Mockito.verify(idempotencyServiceImpl).complete(idempotencyId);
  }

  @Test
  void listenUserCreatedShouldPropagateInProgressStatusToKafkaRetry() {
    final UserCreatedPayload payload =
        UserCreatedPayloadTestDataBuilder.builder().build().userCreatedPayload();
    final UUID idempotencyId = payload.getMessageHeader().getIdempotencyId();
    Mockito.when(idempotencyServiceImpl.claim(idempotencyId))
        .thenReturn(IdempotencyClaimStatus.PROCESSING);

    Assertions.assertThatThrownBy(
            () ->
                userKafkaConsumerImpl.listenUserCreated(
                    payload,
                    UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS,
                    UserMessageConsumerBinding.USER_CREATE_EVENT.getBindingName(),
                    EVENT_ID,
                    "1"))
        .isInstanceOf(IdempotencyInProgressException.class);

    Mockito.verifyNoInteractions(userKafkaConsumerAdapterImpl);
    Mockito.verify(idempotencyServiceImpl).claim(idempotencyId);
  }
}
