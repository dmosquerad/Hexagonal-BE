package com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.consumer.user.impl;

import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentAsynchronousCommand;
import com.architecture.hexagonal.application.usecase.idempotency.process.impl.ProcessIdempotentAsynchronousUseCaseImpl;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.client.consumer.UserEventsConsumer;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserCreatedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserDeletedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserUpdatedPayload;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.adapter.user.impl.UserKafkaConsumerAdapterImpl;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserKafkaConsumerImpl implements UserEventsConsumer {

  private final UserKafkaConsumerAdapterImpl userKafkaConsumerAdapterImpl;
  private final ProcessIdempotentAsynchronousUseCaseImpl processIdempotentAsynchronousUseCaseImpl;

  @Override
  public void listenUserCreated(
      final UserCreatedPayload userCreatedMessage,
      final String receivedTopic,
      final String xEventType,
      final UUID xEventId,
      final String xSchemaVersion) {
    processIdempotentAsynchronousUseCaseImpl.execute(
        ExecuteIdempotentAsynchronousCommand.builder()
            .idempotencyId(userCreatedMessage.getMessageHeader().getIdempotencyId())
            .action(() -> userKafkaConsumerAdapterImpl.listenUserCreated(userCreatedMessage))
            .build());
  }

  @Override
  public void listenUserUpdated(
      final UserUpdatedPayload userUpdatedMessage,
      final String receivedTopic,
      final UUID receivedKey,
      final String xEventType,
      final UUID xEventId,
      final String xSchemaVersion) {
    processIdempotentAsynchronousUseCaseImpl.execute(
        ExecuteIdempotentAsynchronousCommand.builder()
            .idempotencyId(userUpdatedMessage.getMessageHeader().getIdempotencyId())
            .action(() -> userKafkaConsumerAdapterImpl.listenUserUpdated(userUpdatedMessage))
            .build());
  }

  @Override
  public void listenUserDeleted(
      final UserDeletedPayload userDeletedMessage,
      final String receivedTopic,
      final UUID receivedKey,
      final String xEventType,
      final UUID xEventId,
      final String xSchemaVersion) {
    processIdempotentAsynchronousUseCaseImpl.execute(
        ExecuteIdempotentAsynchronousCommand.builder()
            .idempotencyId(userDeletedMessage.getMessageHeader().getIdempotencyId())
            .action(() -> userKafkaConsumerAdapterImpl.listenUserDeleted(userDeletedMessage))
            .build());
  }
}
