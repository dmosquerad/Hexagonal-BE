package com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.consumer.user.config;

import com.architecture.hexagonal.contract.inbound.messaging.kafka.client.consumer.UserEventsConsumer;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.header.HeaderName;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserCreatedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserDeletedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserUpdatedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.naming.router.UserMessageConsumerBinding;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.consumer.user.impl.UserKafkaConsumerImpl;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.databuilder.message.UserCreatedPayloadTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.databuilder.message.UserDeletedPayloadTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.databuilder.message.UserUpdatedPayloadTestDataBuilder;
import java.util.UUID;
import java.util.function.Consumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;

@ExtendWith(MockitoExtension.class)
class UserKafkaStreamConfigTest {

  @Mock private UserKafkaConsumerImpl userKafkaConsumerImpl;

  private UserKafkaStreamConfig userKafkaStreamConfig;

  @BeforeEach
  void setUp() {
    userKafkaStreamConfig = new UserKafkaStreamConfig(userKafkaConsumerImpl);
  }

  @Test
  void userCreateShouldDispatchPayloadAndHeadersToConsumer() {
    final UserCreatedPayload payload =
        UserCreatedPayloadTestDataBuilder.builder().build().userCreatedPayload();
    final String eventType = UserMessageConsumerBinding.USER_CREATE_EVENT.getBindingName();
    final UUID eventId = UUID.fromString("00000000-0000-0000-0000-000000000021");
    final String schemaVersion = "1";
    final Consumer<Message<UserCreatedPayload>> userCreate = userKafkaStreamConfig.userCreate();

    userCreate.accept(
        MessageBuilder.withPayload(payload)
            .setHeader(HeaderName.EVENT_TYPE_HEADER, eventType)
            .setHeader(HeaderName.EVENT_ID_HEADER, eventId.toString())
            .setHeader(HeaderName.SCHEMA_VERSION_HEADER, schemaVersion)
            .build());

    Mockito.verify(userKafkaConsumerImpl)
        .listenUserCreated(
            payload,
            UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS,
            eventType,
            eventId,
            schemaVersion);
  }

  @Test
  void userUpdateShouldDispatchPayloadKeyAndHeadersToConsumer() {
    final UserUpdatedPayload payload =
        UserUpdatedPayloadTestDataBuilder.builder().build().userUpdatedPayload();
    final String eventType = UserMessageConsumerBinding.USER_UPDATE_EVENT.getBindingName();
    final UUID eventId = UUID.fromString("00000000-0000-0000-0000-000000000022");
    final String schemaVersion = "1";
    final Consumer<Message<UserUpdatedPayload>> userUpdate = userKafkaStreamConfig.userUpdate();

    userUpdate.accept(
        MessageBuilder.withPayload(payload)
            .setHeader(HeaderName.EVENT_TYPE_HEADER, eventType)
            .setHeader(HeaderName.EVENT_ID_HEADER, eventId.toString())
            .setHeader(HeaderName.SCHEMA_VERSION_HEADER, schemaVersion)
            .build());

    Mockito.verify(userKafkaConsumerImpl)
        .listenUserUpdated(
            payload,
            UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS,
            payload.getData_().getUserId(),
            eventType,
            eventId,
            schemaVersion);
  }

  @Test
  void userDeleteShouldDispatchPayloadKeyAndHeadersToConsumer() {
    final UserDeletedPayload payload =
        UserDeletedPayloadTestDataBuilder.builder().build().userDeletedPayload();
    final String eventType = UserMessageConsumerBinding.USER_DELETE_EVENT.getBindingName();
    final UUID eventId = UUID.fromString("00000000-0000-0000-0000-000000000023");
    final String schemaVersion = "1";
    final Consumer<Message<UserDeletedPayload>> userDelete = userKafkaStreamConfig.userDelete();

    userDelete.accept(
        MessageBuilder.withPayload(payload)
            .setHeader(HeaderName.EVENT_TYPE_HEADER, eventType)
            .setHeader(HeaderName.EVENT_ID_HEADER, eventId.toString())
            .setHeader(HeaderName.SCHEMA_VERSION_HEADER, schemaVersion)
            .build());

    Mockito.verify(userKafkaConsumerImpl)
        .listenUserDeleted(
            payload,
            UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS,
            payload.getData_().getUserId(),
            eventType,
            eventId,
            schemaVersion);
  }
}
