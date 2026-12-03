package com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.consumer.impl;

import com.architecture.hexagonal.application.databuilder.model.vo.time.DateTestDataBuilder;
import com.architecture.hexagonal.application.model.command.inbox.RegisterInboxCommand;
import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.application.model.command.user.DeleteUserCommand;
import com.architecture.hexagonal.application.model.command.user.UpdateUserCommand;
import com.architecture.hexagonal.application.model.vo.time.Date;
import com.architecture.hexagonal.application.usecase.inbox.command.persist.PersistInboxUseCase;
import com.architecture.hexagonal.application.usecase.user.command.create.CreateUserUseCase;
import com.architecture.hexagonal.application.usecase.user.command.delete.DeleteUserUseCase;
import com.architecture.hexagonal.application.usecase.user.command.update.UpdateUserUseCase;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.client.consumer.UserEventsConsumer;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserCreatedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserDeletedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserUpdatedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.naming.router.UserMessageConsumerBinding;
import com.architecture.hexagonal.domain.databuilder.model.vo.time.TestTime;
import com.architecture.hexagonal.domain.model.vo.payload.ActionType;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.databuilder.command.RegisterInboxCommandTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.databuilder.message.UserCreatedPayloadTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.databuilder.message.UserDeletedPayloadTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.databuilder.message.UserUpdatedPayloadTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.mapper.CreateUserCommandMapper;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.mapper.DeleteUserCommandMapper;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.mapper.RegisterInboxCommandMapper;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.mapper.UpdateUserCommandMapper;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserKafkaConsumerImplTest {

  @InjectMocks private UserKafkaConsumerImpl userKafkaConsumer;

  @Mock private CreateUserUseCase createUserUseCase;
  @Mock private UpdateUserUseCase updateUserUseCase;
  @Mock private DeleteUserUseCase deleteUserUseCase;
  @Mock private PersistInboxUseCase persistInboxUseCase;

  @Spy
  private CreateUserCommandMapper createUserCommandMapper =
      Mappers.getMapper(CreateUserCommandMapper.class);

  @Spy
  private UpdateUserCommandMapper updateUserCommandMapper =
      Mappers.getMapper(UpdateUserCommandMapper.class);

  @Spy
  private DeleteUserCommandMapper deleteUserCommandMapper =
      Mappers.getMapper(DeleteUserCommandMapper.class);

  @Spy
  private RegisterInboxCommandMapper registerInboxCommandMapper =
      Mappers.getMapper(RegisterInboxCommandMapper.class);

  @Spy private Clock clock = TestTime.FIXED_CLOCK;

  @Test
  void consumeUserCreatedShouldExecuteCommandWithoutSavingInboxOnSuccess() {
    final UserCreatedPayload message =
        UserCreatedPayloadTestDataBuilder.builder().build().userCreatedPayload();

    userKafkaConsumer.listenUserCreated(
        message,
        UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS,
        UserMessageConsumerBinding.USER_CREATE_EVENT.getBindingName(),
        UUID.randomUUID(),
        "1");

    Mockito.verify(createUserUseCase).execute(Mockito.any(CreateUserCommand.class));
    Mockito.verifyNoInteractions(persistInboxUseCase);
  }

  @Test
  void consumeUserCreatedShouldRegisterInboxWhenCommandExecutionFails() {
    final UserCreatedPayload message =
        UserCreatedPayloadTestDataBuilder.builder().build().userCreatedPayload();
    final OffsetDateTime dateTime = OffsetDateTime.now(clock);
    final Date createdAt =
        DateTestDataBuilder.builder()
            .date(dateTime.toInstant())
            .zone(dateTime.getOffset().getId())
            .build()
            .date();
    Mockito.doThrow(new IllegalStateException("command failed"))
        .when(createUserUseCase)
        .execute(Mockito.any(CreateUserCommand.class));

    userKafkaConsumer.listenUserCreated(
        message,
        UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS,
        UserMessageConsumerBinding.USER_CREATE_EVENT.getBindingName(),
        UUID.randomUUID(),
        "1");

    Mockito.verify(createUserUseCase).execute(Mockito.any(CreateUserCommand.class));
    final ArgumentCaptor<RegisterInboxCommand> inboxCaptor =
        ArgumentCaptor.forClass(RegisterInboxCommand.class);
    Mockito.verify(persistInboxUseCase).execute(inboxCaptor.capture());
    final RegisterInboxCommand expected =
        RegisterInboxCommandTestDataBuilder.builder()
            .data(message.getData_())
            .aggregateId(null)
            .createdAt(createdAt)
            .build()
            .registerInboxCommand();
    Assertions.assertThat(inboxCaptor.getValue()).usingRecursiveComparison().isEqualTo(expected);
  }

  @Test
  void consumeUserUpdatedShouldExecuteCommandWithoutSavingInboxOnSuccess() {
    final UserUpdatedPayload message =
        UserUpdatedPayloadTestDataBuilder.builder().build().userUpdatedPayload();

    userKafkaConsumer.listenUserUpdated(
        message,
        UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS,
        message.getData_().getUserId(),
        UserMessageConsumerBinding.USER_UPDATE_EVENT.getBindingName(),
        UUID.randomUUID(),
        "1");

    Mockito.verify(updateUserUseCase).execute(Mockito.any(UpdateUserCommand.class));
    Mockito.verifyNoInteractions(persistInboxUseCase);
  }

  @Test
  void consumeUserUpdatedShouldRegisterInboxWhenCommandExecutionFails() {
    final UserUpdatedPayload message =
        UserUpdatedPayloadTestDataBuilder.builder().build().userUpdatedPayload();
    final OffsetDateTime dateTime = OffsetDateTime.now(clock);
    final Date createdAt =
        DateTestDataBuilder.builder()
            .date(dateTime.toInstant())
            .zone(dateTime.getOffset().getId())
            .build()
            .date();
    Mockito.doThrow(new IllegalStateException("command failed"))
        .when(updateUserUseCase)
        .execute(Mockito.any(UpdateUserCommand.class));

    userKafkaConsumer.listenUserUpdated(
        message,
        UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS,
        message.getData_().getUserId(),
        UserMessageConsumerBinding.USER_UPDATE_EVENT.getBindingName(),
        UUID.randomUUID(),
        "1");

    Mockito.verify(updateUserUseCase).execute(Mockito.any(UpdateUserCommand.class));
    final ArgumentCaptor<RegisterInboxCommand> inboxCaptor =
        ArgumentCaptor.forClass(RegisterInboxCommand.class);
    Mockito.verify(persistInboxUseCase).execute(inboxCaptor.capture());
    final RegisterInboxCommand expected =
        RegisterInboxCommandTestDataBuilder.builder()
            .data(message.getData_())
            .aggregateId(message.getData_().getUserId())
            .action(ActionType.UserActionType.USER_UPDATED.getActionType())
            .createdAt(createdAt)
            .build()
            .registerInboxCommand();
    Assertions.assertThat(inboxCaptor.getValue()).usingRecursiveComparison().isEqualTo(expected);
  }

  @Test
  void consumeUserDeletedShouldExecuteCommandWithoutSavingInboxOnSuccess() {
    final UserDeletedPayload message =
        UserDeletedPayloadTestDataBuilder.builder().build().userDeletedPayload();

    userKafkaConsumer.listenUserDeleted(
        message,
        UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS,
        message.getData_().getUserId(),
        UserMessageConsumerBinding.USER_DELETE_EVENT.getBindingName(),
        UUID.randomUUID(),
        "1");

    Mockito.verify(deleteUserUseCase).execute(Mockito.any(DeleteUserCommand.class));
    Mockito.verifyNoInteractions(persistInboxUseCase);
  }

  @Test
  void consumeUserDeletedShouldRegisterInboxWhenCommandExecutionFails() {
    final UserDeletedPayload message =
        UserDeletedPayloadTestDataBuilder.builder().build().userDeletedPayload();
    final OffsetDateTime dateTime = OffsetDateTime.now(clock);
    final Date createdAt =
        DateTestDataBuilder.builder()
            .date(dateTime.toInstant())
            .zone(dateTime.getOffset().getId())
            .build()
            .date();
    Mockito.doThrow(new IllegalStateException("command failed"))
        .when(deleteUserUseCase)
        .execute(Mockito.any(DeleteUserCommand.class));

    userKafkaConsumer.listenUserDeleted(
        message,
        UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS,
        message.getData_().getUserId(),
        UserMessageConsumerBinding.USER_DELETE_EVENT.getBindingName(),
        UUID.randomUUID(),
        "1");

    Mockito.verify(deleteUserUseCase).execute(Mockito.any(DeleteUserCommand.class));
    final ArgumentCaptor<RegisterInboxCommand> inboxCaptor =
        ArgumentCaptor.forClass(RegisterInboxCommand.class);
    Mockito.verify(persistInboxUseCase).execute(inboxCaptor.capture());
    final RegisterInboxCommand expected =
        RegisterInboxCommandTestDataBuilder.builder()
            .data(message.getData_())
            .aggregateId(message.getData_().getUserId())
            .action(ActionType.UserActionType.USER_DELETED.getActionType())
            .createdAt(createdAt)
            .build()
            .registerInboxCommand();
    Assertions.assertThat(inboxCaptor.getValue()).usingRecursiveComparison().isEqualTo(expected);
  }
}
