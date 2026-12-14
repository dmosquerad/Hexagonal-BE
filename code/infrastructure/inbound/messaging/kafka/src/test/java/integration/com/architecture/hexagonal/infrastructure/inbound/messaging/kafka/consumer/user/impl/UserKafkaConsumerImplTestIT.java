package com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.consumer.user.impl;

import com.architecture.hexagonal.application.model.command.inbox.RegisterInboxCommand;
import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.application.model.command.user.DeleteUserCommand;
import com.architecture.hexagonal.application.model.command.user.UpdateUserCommand;
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencyAsynchronousServiceImpl;
import com.architecture.hexagonal.application.usecase.inbox.command.persist.impl.PersistInboxUseCaseImpl;
import com.architecture.hexagonal.application.usecase.idempotency.process.impl.ProcessIdempotentAsynchronousUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.create.impl.CreateUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.delete.impl.DeleteUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.update.impl.UpdateUserUseCaseImpl;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.client.consumer.UserEventsConsumer;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserCreatedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserDeletedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserUpdatedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.naming.router.UserMessageConsumerBinding;
import com.architecture.hexagonal.domain.model.vo.payload.ActionType;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencyAsynchronousRepositoryPort;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.config.TestApplication;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.adapter.user.impl.UserKafkaConsumerAdapterImpl;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.consumer.user.impl.UserKafkaConsumerImpl;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.databuilder.command.RegisterInboxCommandTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.databuilder.message.UserCreatedPayloadTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.databuilder.message.UserDeletedPayloadTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.databuilder.message.UserUpdatedPayloadTestDataBuilder;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

@SpringBootTest(classes = UserKafkaConsumerImpl.class)
@ContextConfiguration(classes = TestApplication.class)
@Import({IdempotencyAsynchronousServiceImpl.class, ProcessIdempotentAsynchronousUseCaseImpl.class})
class UserKafkaConsumerImplTestIT {

  @Autowired private UserKafkaConsumerImpl userKafkaConsumerImpl;

  @MockitoSpyBean private UserKafkaConsumerAdapterImpl userKafkaConsumerAdapterImpl;

  @MockitoBean private CreateUserUseCaseImpl createUserUseCaseImpl;
  @MockitoBean private UpdateUserUseCaseImpl updateUserUseCaseImpl;
  @MockitoBean private DeleteUserUseCaseImpl deleteUserUseCaseImpl;
  @MockitoBean private PersistInboxUseCaseImpl persistInboxUseCaseImpl;
  @MockitoBean private IdempotencyAsynchronousRepositoryPort idempotencyRepositoryWritePort;

  @Test
  void consumeUserCreatedShouldMapCommandWithoutPersistingInboxOnSuccess() {
    final UserCreatedPayload message =
        UserCreatedPayloadTestDataBuilder.builder().build().userCreatedPayload();
    final UUID eventId = UUID.fromString("00000000-0000-0000-0000-000000000031");
    Mockito.when(
            idempotencyRepositoryWritePort.claim(
                message.getMessageHeader().getIdempotencyId()))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    userKafkaConsumerImpl.listenUserCreated(
        message,
        UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS,
        UserMessageConsumerBinding.USER_CREATE_EVENT.getBindingName(),
        eventId,
        "1");

    final ArgumentCaptor<CreateUserCommand> commandCaptor =
        ArgumentCaptor.forClass(CreateUserCommand.class);
    Mockito.verify(createUserUseCaseImpl).execute(commandCaptor.capture());
    final CreateUserCommand expected =
        CreateUserCommand.builder()
            .name(message.getData_().getName())
            .email(message.getData_().getEmail())
            .build();
    Assertions.assertThat(commandCaptor.getValue())
        .usingRecursiveComparison()
        .isEqualTo(expected);
    Mockito.verify(persistInboxUseCaseImpl, Mockito.never()).execute(Mockito.any(RegisterInboxCommand.class));
  }

  @Test
  void consumeUserCreatedShouldRegisterInboxWhenCommandExecutionFails() {
    final UserCreatedPayload message =
        UserCreatedPayloadTestDataBuilder.builder().build().userCreatedPayload();
    final UUID eventId = UUID.fromString("00000000-0000-0000-0000-000000000032");
    Mockito.when(
            idempotencyRepositoryWritePort.claim(
                message.getMessageHeader().getIdempotencyId()))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);
    Mockito.doThrow(new IllegalStateException("command failed"))
        .when(createUserUseCaseImpl).execute(Mockito.any(CreateUserCommand.class));

    userKafkaConsumerImpl.listenUserCreated(
        message,
        UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS,
        UserMessageConsumerBinding.USER_CREATE_EVENT.getBindingName(),
        eventId,
        "1");

    Mockito.verify(createUserUseCaseImpl).execute(Mockito.any(CreateUserCommand.class));
    final ArgumentCaptor<RegisterInboxCommand> inboxCaptor =
        ArgumentCaptor.forClass(RegisterInboxCommand.class);
    Mockito.verify(persistInboxUseCaseImpl).execute(inboxCaptor.capture());
    final RegisterInboxCommand expected =
        RegisterInboxCommandTestDataBuilder.builder()
            .aggregateId(null)
            .build()
            .registerInboxCommand();
    Assertions.assertThat(inboxCaptor.getValue())
        .usingRecursiveComparison()
        .ignoringFields("createdAt")
        .isEqualTo(expected);
  }

  @Test
  void consumeUserUpdatedShouldMapCommandWithoutPersistingInboxOnSuccess() {
    final UserUpdatedPayload message =
        UserUpdatedPayloadTestDataBuilder.builder().build().userUpdatedPayload();
    final UUID eventId = UUID.fromString("00000000-0000-0000-0000-000000000033");
    Mockito.when(
            idempotencyRepositoryWritePort.claim(
                message.getMessageHeader().getIdempotencyId()))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    userKafkaConsumerImpl.listenUserUpdated(
        message,
        UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS,
        message.getData_().getUserId(),
        UserMessageConsumerBinding.USER_UPDATE_EVENT.getBindingName(),
        eventId,
        "1");

    final ArgumentCaptor<UpdateUserCommand> commandCaptor =
        ArgumentCaptor.forClass(UpdateUserCommand.class);
    Mockito.verify(updateUserUseCaseImpl).execute(commandCaptor.capture());
    final UpdateUserCommand expected =
        UpdateUserCommand.builder()
            .userId(message.getData_().getUserId())
            .name(message.getData_().getName())
            .email(message.getData_().getEmail())
            .build();
    Assertions.assertThat(commandCaptor.getValue())
        .usingRecursiveComparison()
        .isEqualTo(expected);
    Mockito.verify(persistInboxUseCaseImpl, Mockito.never()).execute(Mockito.any(RegisterInboxCommand.class));
  }

  @Test
  void consumeUserUpdatedShouldRegisterInboxWhenCommandExecutionFails() {
    final UserUpdatedPayload message =
        UserUpdatedPayloadTestDataBuilder.builder().build().userUpdatedPayload();
    final UUID eventId = UUID.fromString("00000000-0000-0000-0000-000000000034");
    Mockito.when(
            idempotencyRepositoryWritePort.claim(
                message.getMessageHeader().getIdempotencyId()))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);
    Mockito.doThrow(new IllegalStateException("command failed"))
        .when(updateUserUseCaseImpl).execute(Mockito.any(UpdateUserCommand.class));

    userKafkaConsumerImpl.listenUserUpdated(
        message,
        UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS,
        message.getData_().getUserId(),
        UserMessageConsumerBinding.USER_UPDATE_EVENT.getBindingName(),
        eventId,
        "1");

    Mockito.verify(updateUserUseCaseImpl).execute(Mockito.any(UpdateUserCommand.class));
    final ArgumentCaptor<RegisterInboxCommand> inboxCaptor =
        ArgumentCaptor.forClass(RegisterInboxCommand.class);
    Mockito.verify(persistInboxUseCaseImpl).execute(inboxCaptor.capture());
    final RegisterInboxCommand expected =
        RegisterInboxCommandTestDataBuilder.builder()
            .data(message.getData_())
            .action(ActionType.UserActionType.USER_UPDATED.getActionType())
            .aggregateId(message.getData_().getUserId())
            .build()
            .registerInboxCommand();
    Assertions.assertThat(inboxCaptor.getValue())
        .usingRecursiveComparison()
        .ignoringFields("createdAt")
        .isEqualTo(expected);
  }

  @Test
  void consumeUserDeletedShouldMapCommandWithoutPersistingInboxOnSuccess() {
    final UserDeletedPayload message =
        UserDeletedPayloadTestDataBuilder.builder().build().userDeletedPayload();
    final UUID eventId = UUID.fromString("00000000-0000-0000-0000-000000000035");
    Mockito.when(
            idempotencyRepositoryWritePort.claim(
                message.getMessageHeader().getIdempotencyId()))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    userKafkaConsumerImpl.listenUserDeleted(
        message,
        UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS,
        message.getData_().getUserId(),
        UserMessageConsumerBinding.USER_DELETE_EVENT.getBindingName(),
        eventId,
        "1");

    final ArgumentCaptor<DeleteUserCommand> commandCaptor =
        ArgumentCaptor.forClass(DeleteUserCommand.class);
    Mockito.verify(deleteUserUseCaseImpl).execute(commandCaptor.capture());
    final DeleteUserCommand expected =
        DeleteUserCommand.builder().userId(message.getData_().getUserId()).build();
    Assertions.assertThat(commandCaptor.getValue())
        .usingRecursiveComparison()
        .isEqualTo(expected);
    Mockito.verify(persistInboxUseCaseImpl, Mockito.never()).execute(Mockito.any(RegisterInboxCommand.class));
  }

  @Test
  void consumeUserDeletedShouldRegisterInboxWhenCommandExecutionFails() {
    final UserDeletedPayload message =
        UserDeletedPayloadTestDataBuilder.builder().build().userDeletedPayload();
    final UUID eventId = UUID.fromString("00000000-0000-0000-0000-000000000036");
    Mockito.when(
            idempotencyRepositoryWritePort.claim(
                message.getMessageHeader().getIdempotencyId()))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);
    Mockito.doThrow(new IllegalStateException("command failed"))
        .when(deleteUserUseCaseImpl).execute(Mockito.any(DeleteUserCommand.class));

    userKafkaConsumerImpl.listenUserDeleted(
        message,
        UserEventsConsumer.USER_EVENTS_TOPIC_ADDRESS,
        message.getData_().getUserId(),
        UserMessageConsumerBinding.USER_DELETE_EVENT.getBindingName(),
        eventId,
        "1");

    Mockito.verify(deleteUserUseCaseImpl).execute(Mockito.any(DeleteUserCommand.class));
    final ArgumentCaptor<RegisterInboxCommand> inboxCaptor =
        ArgumentCaptor.forClass(RegisterInboxCommand.class);
    Mockito.verify(persistInboxUseCaseImpl).execute(inboxCaptor.capture());
    final RegisterInboxCommand expected =
        RegisterInboxCommandTestDataBuilder.builder()
            .data(message.getData_())
            .action(ActionType.UserActionType.USER_DELETED.getActionType())
            .aggregateId(message.getData_().getUserId())
            .build()
            .registerInboxCommand();
    Assertions.assertThat(inboxCaptor.getValue())
        .usingRecursiveComparison()
        .ignoringFields("createdAt")
        .isEqualTo(expected);
  }
}
