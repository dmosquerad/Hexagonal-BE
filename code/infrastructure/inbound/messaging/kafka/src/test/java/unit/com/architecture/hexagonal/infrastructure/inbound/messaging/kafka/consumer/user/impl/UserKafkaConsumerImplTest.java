package com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.consumer.user.impl;

import com.architecture.hexagonal.contract.inbound.messaging.kafka.client.consumer.UserEventsConsumer;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserCreatedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserDeletedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserUpdatedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.naming.router.UserMessageConsumerBinding;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.adapter.user.impl.UserKafkaConsumerAdapterImpl;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.databuilder.message.UserCreatedPayloadTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.databuilder.message.UserDeletedPayloadTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.databuilder.message.UserUpdatedPayloadTestDataBuilder;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserKafkaConsumerImplTest {

  @Mock private UserKafkaConsumerAdapterImpl userKafkaConsumerAdapterImpl;
  private UserKafkaConsumerImpl userKafkaConsumerImpl;

  @BeforeEach
  void setUp() {
    userKafkaConsumerImpl = new UserKafkaConsumerImpl(userKafkaConsumerAdapterImpl);
  }

  @Test
  void listenUserCreatedShouldDelegateToAdapter() {
    final UserCreatedPayload payload =
        UserCreatedPayloadTestDataBuilder.builder().build().userCreatedPayload();
    final String eventType = UserMessageConsumerBinding.USER_CREATE_EVENT.getBindingName();
    final UUID eventId = UUID.randomUUID();

    userKafkaConsumerImpl.listenUserCreated(
        payload, UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS, eventType, eventId, "1");

    Mockito.verify(userKafkaConsumerAdapterImpl).listenUserCreated(payload);
  }

  @Test
  void listenUserUpdatedShouldDelegateToAdapter() {
    final UserUpdatedPayload payload =
        UserUpdatedPayloadTestDataBuilder.builder().build().userUpdatedPayload();
    final String eventType = UserMessageConsumerBinding.USER_UPDATE_EVENT.getBindingName();
    final UUID eventId = UUID.randomUUID();
    final UUID receivedKey = payload.getData_().getUserId();

    userKafkaConsumerImpl.listenUserUpdated(
        payload,
        UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS,
        receivedKey,
        eventType,
        eventId,
        "1");

    Mockito.verify(userKafkaConsumerAdapterImpl).listenUserUpdated(payload);
  }

  @Test
  void listenUserDeletedShouldDelegateToAdapter() {
    final UserDeletedPayload payload =
        UserDeletedPayloadTestDataBuilder.builder().build().userDeletedPayload();
    final String eventType = UserMessageConsumerBinding.USER_DELETE_EVENT.getBindingName();
    final UUID eventId = UUID.randomUUID();
    final UUID receivedKey = payload.getData_().getUserId();

    userKafkaConsumerImpl.listenUserDeleted(
        payload,
        UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS,
        receivedKey,
        eventType,
        eventId,
        "1");

    Mockito.verify(userKafkaConsumerAdapterImpl).listenUserDeleted(payload);
  }
}
