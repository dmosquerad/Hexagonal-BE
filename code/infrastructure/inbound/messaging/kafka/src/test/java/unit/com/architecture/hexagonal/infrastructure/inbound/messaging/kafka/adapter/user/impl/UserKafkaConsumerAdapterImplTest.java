package com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.adapter.user.impl;

import com.architecture.hexagonal.application.databuilder.model.vo.time.DateTestDataBuilder;
import com.architecture.hexagonal.application.exception.IdempotencyInProgressException;
import com.architecture.hexagonal.application.model.command.inbox.RegisterInboxCommand;
import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.application.model.command.user.DeleteUserCommand;
import com.architecture.hexagonal.application.model.command.user.UpdateUserCommand;
import com.architecture.hexagonal.application.model.vo.time.Date;
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencyAsynchronousServiceImpl;
import com.architecture.hexagonal.application.usecase.idempotency.process.impl.ProcessIdempotentAsynchronousUseCaseImpl;
import com.architecture.hexagonal.application.usecase.inbox.command.persist.impl.PersistInboxUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.create.impl.CreateUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.delete.impl.DeleteUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.update.impl.UpdateUserUseCaseImpl;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserCreatedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserDeletedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserUpdatedPayload;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyResultTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyResultValueTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.time.TestTime;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.payload.ActionType;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencyAsynchronousRepositoryPort;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.databuilder.command.RegisterInboxCommandTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.databuilder.message.UserCreatedPayloadTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.databuilder.message.UserDeletedPayloadTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.databuilder.message.UserUpdatedPayloadTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.mapper.RegisterInboxCommandMapper;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.mapper.UserCommandMapper;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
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

@ExtendWith(MockitoExtension.class)
class UserKafkaConsumerAdapterImplTest {

  @Mock private IdempotencyAsynchronousRepositoryPort idempotencyRepositoryWritePort;
  @Mock private CreateUserUseCaseImpl createUserUseCaseImpl;
  @Mock private UpdateUserUseCaseImpl updateUserUseCaseImpl;
  @Mock private DeleteUserUseCaseImpl deleteUserUseCaseImpl;
  @Mock private PersistInboxUseCaseImpl persistInboxUseCaseImpl;

  @Spy private UserCommandMapper userCommandMapper = Mappers.getMapper(UserCommandMapper.class);

  @Spy
  private RegisterInboxCommandMapper registerInboxCommandMapper =
      Mappers.getMapper(RegisterInboxCommandMapper.class);

  @Spy private Clock clock = TestTime.FIXED_CLOCK;

  private UserKafkaConsumerAdapterImpl userKafkaConsumerAdapterImpl;

  @BeforeEach
  void setUp() {
    userKafkaConsumerAdapterImpl =
        new UserKafkaConsumerAdapterImpl(
            new ProcessIdempotentAsynchronousUseCaseImpl(
                new IdempotencyAsynchronousServiceImpl(idempotencyRepositoryWritePort)),
            createUserUseCaseImpl,
            updateUserUseCaseImpl,
            deleteUserUseCaseImpl,
            persistInboxUseCaseImpl,
            userCommandMapper,
            registerInboxCommandMapper,
            clock);
  }

  @Test
  void consumeUserCreatedShouldExecuteCommandWithoutSavingInboxOnSuccess() {
    final UserCreatedPayload message =
        UserCreatedPayloadTestDataBuilder.builder().build().userCreatedPayload();
    final UUID idempotencyId = message.getMessageHeader().getIdempotencyId();
    Mockito.when(idempotencyRepositoryWritePort.reserve(idempotencyId)).thenReturn(true);

    userKafkaConsumerAdapterImpl.listenUserCreated(message);

    Mockito.verify(createUserUseCaseImpl).execute(Mockito.any(CreateUserCommand.class));
    Mockito.verifyNoInteractions(persistInboxUseCaseImpl);
    Mockito.verify(idempotencyRepositoryWritePort).save(idempotencyId);
  }

  @Test
  void consumeUserCreatedShouldRegisterInboxWhenCommandExecutionFails() {
    final UserCreatedPayload message =
        UserCreatedPayloadTestDataBuilder.builder().build().userCreatedPayload();
    final UUID idempotencyId = message.getMessageHeader().getIdempotencyId();
    Mockito.when(idempotencyRepositoryWritePort.reserve(idempotencyId)).thenReturn(true);
    final OffsetDateTime dateTime = OffsetDateTime.now(clock);
    final Date createdAt =
        DateTestDataBuilder.builder()
            .date(dateTime.toInstant())
            .zone(dateTime.getOffset().getId())
            .build()
            .date();
    Mockito.doThrow(new IllegalStateException())
        .when(createUserUseCaseImpl)
        .execute(Mockito.any(CreateUserCommand.class));

    userKafkaConsumerAdapterImpl.listenUserCreated(message);

    Mockito.verify(createUserUseCaseImpl).execute(Mockito.any(CreateUserCommand.class));
    final ArgumentCaptor<RegisterInboxCommand> inboxCaptor =
        ArgumentCaptor.forClass(RegisterInboxCommand.class);
    Mockito.verify(persistInboxUseCaseImpl).execute(inboxCaptor.capture());
    final RegisterInboxCommand expected =
        RegisterInboxCommandTestDataBuilder.builder()
            .data(message.getData_())
            .aggregateId(null)
            .createdAt(createdAt)
            .build()
            .registerInboxCommand();
    Assertions.assertThat(inboxCaptor.getValue()).usingRecursiveComparison().isEqualTo(expected);
    Mockito.verify(idempotencyRepositoryWritePort).save(idempotencyId);
  }

  @Test
  void consumeUserUpdatedShouldExecuteCommandWithoutSavingInboxOnSuccess() {
    final UserUpdatedPayload message =
        UserUpdatedPayloadTestDataBuilder.builder().build().userUpdatedPayload();
    final UUID idempotencyId = message.getMessageHeader().getIdempotencyId();
    Mockito.when(idempotencyRepositoryWritePort.reserve(idempotencyId)).thenReturn(true);

    userKafkaConsumerAdapterImpl.listenUserUpdated(message);

    Mockito.verify(updateUserUseCaseImpl).execute(Mockito.any(UpdateUserCommand.class));
    Mockito.verifyNoInteractions(persistInboxUseCaseImpl);
    Mockito.verify(idempotencyRepositoryWritePort).save(idempotencyId);
  }

  @Test
  void consumeUserUpdatedShouldRegisterInboxWhenCommandExecutionFails() {
    final UserUpdatedPayload message =
        UserUpdatedPayloadTestDataBuilder.builder().build().userUpdatedPayload();
    final UUID idempotencyId = message.getMessageHeader().getIdempotencyId();
    Mockito.when(idempotencyRepositoryWritePort.reserve(idempotencyId)).thenReturn(true);
    final OffsetDateTime dateTime = OffsetDateTime.now(clock);
    final Date createdAt =
        DateTestDataBuilder.builder()
            .date(dateTime.toInstant())
            .zone(dateTime.getOffset().getId())
            .build()
            .date();
    Mockito.doThrow(new IllegalStateException())
        .when(updateUserUseCaseImpl)
        .execute(Mockito.any(UpdateUserCommand.class));

    userKafkaConsumerAdapterImpl.listenUserUpdated(message);

    Mockito.verify(updateUserUseCaseImpl).execute(Mockito.any(UpdateUserCommand.class));
    final ArgumentCaptor<RegisterInboxCommand> inboxCaptor =
        ArgumentCaptor.forClass(RegisterInboxCommand.class);
    Mockito.verify(persistInboxUseCaseImpl).execute(inboxCaptor.capture());
    final RegisterInboxCommand expected =
        RegisterInboxCommandTestDataBuilder.builder()
            .data(message.getData_())
            .aggregateId(message.getData_().getUserId())
            .action(ActionType.UserActionType.USER_UPDATED.getActionType())
            .createdAt(createdAt)
            .build()
            .registerInboxCommand();
    Assertions.assertThat(inboxCaptor.getValue()).usingRecursiveComparison().isEqualTo(expected);
    Mockito.verify(idempotencyRepositoryWritePort).save(idempotencyId);
  }

  @Test
  void consumeUserDeletedShouldExecuteCommandWithoutSavingInboxOnSuccess() {
    final UserDeletedPayload message =
        UserDeletedPayloadTestDataBuilder.builder().build().userDeletedPayload();
    final UUID idempotencyId = message.getMessageHeader().getIdempotencyId();
    Mockito.when(idempotencyRepositoryWritePort.reserve(idempotencyId)).thenReturn(true);

    userKafkaConsumerAdapterImpl.listenUserDeleted(message);

    Mockito.verify(deleteUserUseCaseImpl).execute(Mockito.any(DeleteUserCommand.class));
    Mockito.verifyNoInteractions(persistInboxUseCaseImpl);
    Mockito.verify(idempotencyRepositoryWritePort).save(idempotencyId);
  }

  @Test
  void consumeUserDeletedShouldRegisterInboxWhenCommandExecutionFails() {
    final UserDeletedPayload message =
        UserDeletedPayloadTestDataBuilder.builder().build().userDeletedPayload();
    final UUID idempotencyId = message.getMessageHeader().getIdempotencyId();
    Mockito.when(idempotencyRepositoryWritePort.reserve(idempotencyId)).thenReturn(true);
    final OffsetDateTime dateTime = OffsetDateTime.now(clock);
    final Date createdAt =
        DateTestDataBuilder.builder()
            .date(dateTime.toInstant())
            .zone(dateTime.getOffset().getId())
            .build()
            .date();
    Mockito.doThrow(new IllegalStateException())
        .when(deleteUserUseCaseImpl)
        .execute(Mockito.any(DeleteUserCommand.class));

    userKafkaConsumerAdapterImpl.listenUserDeleted(message);

    Mockito.verify(deleteUserUseCaseImpl).execute(Mockito.any(DeleteUserCommand.class));
    final ArgumentCaptor<RegisterInboxCommand> inboxCaptor =
        ArgumentCaptor.forClass(RegisterInboxCommand.class);
    Mockito.verify(persistInboxUseCaseImpl).execute(inboxCaptor.capture());
    final RegisterInboxCommand expected =
        RegisterInboxCommandTestDataBuilder.builder()
            .data(message.getData_())
            .aggregateId(message.getData_().getUserId())
            .action(ActionType.UserActionType.USER_DELETED.getActionType())
            .createdAt(createdAt)
            .build()
            .registerInboxCommand();
    Assertions.assertThat(inboxCaptor.getValue()).usingRecursiveComparison().isEqualTo(expected);
    Mockito.verify(idempotencyRepositoryWritePort).save(idempotencyId);
  }

  @Test
  void consumeUserCreatedShouldPropagateInProgressStatusToKafkaRetry() {
    final UserCreatedPayload message =
        UserCreatedPayloadTestDataBuilder.builder().build().userCreatedPayload();
    final UUID idempotencyId = message.getMessageHeader().getIdempotencyId();
    Mockito.when(idempotencyRepositoryWritePort.reserve(idempotencyId)).thenReturn(false);
    Mockito.when(idempotencyRepositoryWritePort.find(idempotencyId))
        .thenReturn(
            Optional.of(
                IdempotencyResultTestDataBuilder.<Void>builder()
                    .idempotencyKey(idempotencyId)
                    .value(
                        IdempotencyResultValueTestDataBuilder.<Void>builder()
                            .status(IdempotencyClaimStatus.PROCESSING)
                            .build())
                    .build()
                    .idempotencyResult()));

    Assertions.assertThatThrownBy(() -> userKafkaConsumerAdapterImpl.listenUserCreated(message))
        .isInstanceOf(IdempotencyInProgressException.class);

    Mockito.verifyNoInteractions(createUserUseCaseImpl, persistInboxUseCaseImpl);
    Mockito.verify(idempotencyRepositoryWritePort).reserve(idempotencyId);
    Mockito.verify(idempotencyRepositoryWritePort).find(idempotencyId);
  }
}
