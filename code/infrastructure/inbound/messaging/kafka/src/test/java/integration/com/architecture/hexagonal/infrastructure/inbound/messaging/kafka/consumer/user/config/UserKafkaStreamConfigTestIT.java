package com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.consumer.user.config;

import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.application.model.command.user.DeleteUserCommand;
import com.architecture.hexagonal.application.model.command.user.UpdateUserCommand;
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencyAsynchronousServiceImpl;
import com.architecture.hexagonal.application.usecase.inbox.command.persist.impl.PersistInboxUseCaseImpl;
import com.architecture.hexagonal.application.usecase.idempotency.process.impl.ProcessIdempotentAsynchronousUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.create.impl.CreateUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.delete.impl.DeleteUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.update.impl.UpdateUserUseCaseImpl;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.header.HeaderName;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserCreatedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserDeletedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserUpdatedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.naming.router.UserMessageConsumerBinding;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencyAsynchronousRepositoryPort;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.config.TestApplication;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.consumer.user.impl.UserKafkaConsumerImpl;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.adapter.user.impl.UserKafkaConsumerAdapterImpl;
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
import org.springframework.cloud.stream.binder.test.InputDestination;
import org.springframework.context.annotation.Import;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

@SpringBootTest(classes = UserKafkaConsumerImpl.class)
@ContextConfiguration(classes = TestApplication.class)
@Import({IdempotencyAsynchronousServiceImpl.class, ProcessIdempotentAsynchronousUseCaseImpl.class})
class UserKafkaStreamConfigTestIT {

  @Autowired private InputDestination inputDestination;

  @MockitoSpyBean private UserKafkaConsumerAdapterImpl userKafkaConsumerAdapterImpl;

  @MockitoBean private CreateUserUseCaseImpl createUserUseCaseImpl;
  @MockitoBean private UpdateUserUseCaseImpl updateUserUseCaseImpl;
  @MockitoBean private DeleteUserUseCaseImpl deleteUserUseCaseImpl;
  @MockitoBean private PersistInboxUseCaseImpl persistInboxUseCaseImpl;
  @MockitoBean private IdempotencyAsynchronousRepositoryPort idempotencyRepositoryWritePort;

  @Test
  void createEventShouldBeDispatchedToCreateUserCommand() {
    final UserCreatedPayload message =
        UserCreatedPayloadTestDataBuilder.builder().build().userCreatedPayload();
    final UUID eventId = UUID.fromString("00000000-0000-0000-0000-000000000024");
    Mockito.when(
            idempotencyRepositoryWritePort.claim(
                message.getMessageHeader().getIdempotencyId()))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    inputDestination.send(
        MessageBuilder.withPayload(message)
            .setHeader(HeaderName.EVENT_TYPE_HEADER, UserMessageConsumerBinding.USER_CREATE_EVENT.getBindingName())
            .setHeader(HeaderName.EVENT_ID_HEADER, eventId.toString())
            .setHeader(HeaderName.SCHEMA_VERSION_HEADER, "1")
            .build());

    final ArgumentCaptor<CreateUserCommand> commandCaptor =
        ArgumentCaptor.forClass(CreateUserCommand.class);
    Mockito.verify(createUserUseCaseImpl).execute(commandCaptor.capture());
    Assertions.assertThat(commandCaptor.getValue().email())
        .isEqualTo(message.getData_().getEmail());
  }

  @Test
  void updateEventShouldBeDispatchedToUpdateUserCommand() {
    final UserUpdatedPayload message =
        UserUpdatedPayloadTestDataBuilder.builder().build().userUpdatedPayload();
    final UUID eventId = UUID.fromString("00000000-0000-0000-0000-000000000025");
    Mockito.when(
            idempotencyRepositoryWritePort.claim(
                message.getMessageHeader().getIdempotencyId()))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    inputDestination.send(
        MessageBuilder.withPayload(message)
            .setHeader(HeaderName.EVENT_TYPE_HEADER, UserMessageConsumerBinding.USER_UPDATE_EVENT.getBindingName())
            .setHeader(HeaderName.EVENT_ID_HEADER, eventId.toString())
            .setHeader(HeaderName.SCHEMA_VERSION_HEADER, "1")
            .build());

    final ArgumentCaptor<UpdateUserCommand> commandCaptor =
        ArgumentCaptor.forClass(UpdateUserCommand.class);
    Mockito.verify(updateUserUseCaseImpl).execute(commandCaptor.capture());
    Assertions.assertThat(commandCaptor.getValue().userId())
        .isEqualTo(message.getData_().getUserId());
  }

  @Test
  void deleteEventShouldBeDispatchedToDeleteUserCommand() {
    final UserDeletedPayload message =
        UserDeletedPayloadTestDataBuilder.builder().build().userDeletedPayload();
    final UUID eventId = UUID.fromString("00000000-0000-0000-0000-000000000026");
    Mockito.when(
            idempotencyRepositoryWritePort.claim(
                message.getMessageHeader().getIdempotencyId()))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    inputDestination.send(
        MessageBuilder.withPayload(message)
            .setHeader(HeaderName.EVENT_TYPE_HEADER, UserMessageConsumerBinding.USER_DELETE_EVENT.getBindingName())
            .setHeader(HeaderName.EVENT_ID_HEADER, eventId.toString())
            .setHeader(HeaderName.SCHEMA_VERSION_HEADER, "1")
            .build());

    final ArgumentCaptor<DeleteUserCommand> commandCaptor =
        ArgumentCaptor.forClass(DeleteUserCommand.class);
    Mockito.verify(deleteUserUseCaseImpl).execute(commandCaptor.capture());
    Assertions.assertThat(commandCaptor.getValue().userId())
        .isEqualTo(message.getData_().getUserId());
  }
}
