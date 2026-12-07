package com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.consumer.user.config;

import com.architecture.hexagonal.contract.inbound.messaging.kafka.client.consumer.UserEventsConsumer;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.header.HeaderName;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserCreatedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserDeletedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserUpdatedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.naming.router.UserMessageConsumerBinding;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.consumer.user.impl.UserKafkaConsumerImpl;
import java.util.UUID;
import java.util.function.Consumer;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Role;
import org.springframework.messaging.Message;

@Configuration
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
@RequiredArgsConstructor
public class UserKafkaStreamConfig {

  private final UserKafkaConsumerImpl userKafkaConsumerImpl;

  @Bean(UserMessageConsumerBinding.Naming.USER_CREATE_ACTION)
  public Consumer<Message<UserCreatedPayload>> userCreate() {
    return message ->
        userKafkaConsumerImpl.listenUserCreated(
            message.getPayload(),
            UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS,
            String.valueOf(message.getHeaders().get(HeaderName.EVENT_TYPE_HEADER)),
            UUID.fromString(String.valueOf(message.getHeaders().get(HeaderName.EVENT_ID_HEADER))),
            String.valueOf(message.getHeaders().get(HeaderName.SCHEMA_VERSION_HEADER)));
  }

  @Bean(UserMessageConsumerBinding.Naming.USER_UPDATE_ACTION)
  public Consumer<Message<UserUpdatedPayload>> userUpdate() {
    return message -> {
      final UserUpdatedPayload payload = message.getPayload();
      userKafkaConsumerImpl.listenUserUpdated(
          payload,
          UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS,
          payload.getData_().getUserId(),
          String.valueOf(message.getHeaders().get(HeaderName.EVENT_TYPE_HEADER)),
          UUID.fromString(String.valueOf(message.getHeaders().get(HeaderName.EVENT_ID_HEADER))),
          String.valueOf(message.getHeaders().get(HeaderName.SCHEMA_VERSION_HEADER)));
    };
  }

  @Bean(UserMessageConsumerBinding.Naming.USER_DELETE_ACTION)
  public Consumer<Message<UserDeletedPayload>> userDelete() {
    return message -> {
      final UserDeletedPayload payload = message.getPayload();
      userKafkaConsumerImpl.listenUserDeleted(
          payload,
          UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS,
          payload.getData_().getUserId(),
          String.valueOf(message.getHeaders().get(HeaderName.EVENT_TYPE_HEADER)),
          UUID.fromString(String.valueOf(message.getHeaders().get(HeaderName.EVENT_ID_HEADER))),
          String.valueOf(message.getHeaders().get(HeaderName.SCHEMA_VERSION_HEADER)));
    };
  }
}
