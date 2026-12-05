package com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.adapter.user.impl;

import com.architecture.hexagonal.application.model.command.inbox.RegisterInboxCommand;
import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.application.model.command.user.DeleteUserCommand;
import com.architecture.hexagonal.application.model.command.user.UpdateUserCommand;
import com.architecture.hexagonal.application.usecase.inbox.command.persist.PersistInboxUseCase;
import com.architecture.hexagonal.application.usecase.user.command.create.CreateUserUseCase;
import com.architecture.hexagonal.application.usecase.user.command.delete.DeleteUserUseCase;
import com.architecture.hexagonal.application.usecase.user.command.update.UpdateUserUseCase;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserCreatedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserDeletedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserUpdatedPayload;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.adapter.user.UserKafkaConsumerAdapter;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.config.KafkaClockConfig;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.mapper.CreateUserCommandMapper;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.mapper.DeleteUserCommandMapper;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.mapper.RegisterInboxCommandMapper;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.mapper.UpdateUserCommandMapper;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.mapper.converter.DateConverter;
import java.time.Clock;
import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserKafkaConsumerAdapterImpl implements UserKafkaConsumerAdapter {

  private final CreateUserUseCase createUserUseCase;
  private final UpdateUserUseCase updateUserUseCase;
  private final DeleteUserUseCase deleteUserUseCase;
  private final PersistInboxUseCase persistInboxUseCase;
  private final CreateUserCommandMapper createUserCommandMapper;
  private final UpdateUserCommandMapper updateUserCommandMapper;
  private final DeleteUserCommandMapper deleteUserCommandMapper;
  private final RegisterInboxCommandMapper registerInboxCommandMapper;

  @Qualifier(KafkaClockConfig.KAFKA_CLOCK)
  private final Clock clock;

  @Override
  public void listenUserCreated(final UserCreatedPayload message) {
    final OffsetDateTime currentDateTime = OffsetDateTime.now(clock);
    try {
      final CreateUserCommand command = createUserCommandMapper.toCreateUserCommand(message);
      createUserUseCase.execute(command);
    } catch (final Exception _) {
      final RegisterInboxCommand inboxCommand =
          registerInboxCommandMapper.toRegisterInboxCommand(message).toBuilder()
              .createdAt(DateConverter.toDate(currentDateTime))
              .build();
      persistInboxUseCase.execute(inboxCommand);
    }
  }

  @Override
  public void listenUserUpdated(final UserUpdatedPayload message) {
    final OffsetDateTime currentDateTime = OffsetDateTime.now(clock);
    try {
      final UpdateUserCommand command = updateUserCommandMapper.toUpdateUserCommand(message);
      updateUserUseCase.execute(command);
    } catch (final Exception _) {
      final RegisterInboxCommand inboxCommand =
          registerInboxCommandMapper.toRegisterInboxCommand(message).toBuilder()
              .createdAt(DateConverter.toDate(currentDateTime))
              .build();
      persistInboxUseCase.execute(inboxCommand);
    }
  }

  @Override
  public void listenUserDeleted(final UserDeletedPayload message) {
    final OffsetDateTime currentDateTime = OffsetDateTime.now(clock);
    try {
      final DeleteUserCommand command = deleteUserCommandMapper.toDeleteUserCommand(message);
      deleteUserUseCase.execute(command);
    } catch (final Exception _) {
      final RegisterInboxCommand inboxCommand =
          registerInboxCommandMapper.toRegisterInboxCommand(message).toBuilder()
              .createdAt(DateConverter.toDate(currentDateTime))
              .build();
      persistInboxUseCase.execute(inboxCommand);
    }
  }
}
