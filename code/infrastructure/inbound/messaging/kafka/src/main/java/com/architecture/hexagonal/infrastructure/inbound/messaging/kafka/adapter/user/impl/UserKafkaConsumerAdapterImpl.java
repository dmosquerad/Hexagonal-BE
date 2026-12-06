package com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.adapter.user.impl;

import com.architecture.hexagonal.application.model.command.inbox.RegisterInboxCommand;
import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.application.model.command.user.DeleteUserCommand;
import com.architecture.hexagonal.application.model.command.user.UpdateUserCommand;
import com.architecture.hexagonal.application.usecase.inbox.command.persist.impl.PersistInboxUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.create.impl.CreateUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.delete.impl.DeleteUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.update.impl.UpdateUserUseCaseImpl;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserCreatedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserDeletedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserUpdatedPayload;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.config.KafkaClockConfig.KafkaBeanNaming;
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
public class UserKafkaConsumerAdapterImpl {

  private final CreateUserUseCaseImpl createUserUseCaseImpl;
  private final UpdateUserUseCaseImpl updateUserUseCaseImpl;
  private final DeleteUserUseCaseImpl deleteUserUseCaseImpl;
  private final PersistInboxUseCaseImpl persistInboxUseCaseImpl;
  private final CreateUserCommandMapper createUserCommandMapper;
  private final UpdateUserCommandMapper updateUserCommandMapper;
  private final DeleteUserCommandMapper deleteUserCommandMapper;
  private final RegisterInboxCommandMapper registerInboxCommandMapper;

  @Qualifier(KafkaBeanNaming.KAFKA_CLOCK)
  private final Clock clock;

  public void listenUserCreated(final UserCreatedPayload message) {
    final OffsetDateTime currentDateTime = OffsetDateTime.now(clock);
    try {
      final CreateUserCommand command = createUserCommandMapper.toCreateUserCommand(message);
      createUserUseCaseImpl.execute(command);
    } catch (final Exception _) {
      final RegisterInboxCommand inboxCommand =
          registerInboxCommandMapper.toRegisterInboxCommand(message).toBuilder()
              .createdAt(DateConverter.toDate(currentDateTime))
              .build();
      persistInboxUseCaseImpl.execute(inboxCommand);
    }
  }

  public void listenUserUpdated(final UserUpdatedPayload message) {
    final OffsetDateTime currentDateTime = OffsetDateTime.now(clock);
    try {
      final UpdateUserCommand command = updateUserCommandMapper.toUpdateUserCommand(message);
      updateUserUseCaseImpl.execute(command);
    } catch (final Exception _) {
      final RegisterInboxCommand inboxCommand =
          registerInboxCommandMapper.toRegisterInboxCommand(message).toBuilder()
              .createdAt(DateConverter.toDate(currentDateTime))
              .build();
      persistInboxUseCaseImpl.execute(inboxCommand);
    }
  }

  public void listenUserDeleted(final UserDeletedPayload message) {
    final OffsetDateTime currentDateTime = OffsetDateTime.now(clock);
    try {
      final DeleteUserCommand command = deleteUserCommandMapper.toDeleteUserCommand(message);
      deleteUserUseCaseImpl.execute(command);
    } catch (final Exception _) {
      final RegisterInboxCommand inboxCommand =
          registerInboxCommandMapper.toRegisterInboxCommand(message).toBuilder()
              .createdAt(DateConverter.toDate(currentDateTime))
              .build();
      persistInboxUseCaseImpl.execute(inboxCommand);
    }
  }
}
