package com.architecture.hexagonal.infrastructure.inbox.service;

import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.application.model.command.user.DeleteUserCommand;
import com.architecture.hexagonal.application.model.command.user.UpdateUserCommand;
import com.architecture.hexagonal.application.usecase.user.command.create.impl.CreateUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.delete.impl.DeleteUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.update.impl.UpdateUserUseCaseImpl;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserCreatedData;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserDeletedData;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserUpdatedData;
import com.architecture.hexagonal.domain.databuilder.model.entity.inbox.InboxTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.payload.PayloadVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.inbox.Inbox;
import com.architecture.hexagonal.domain.model.vo.payload.ActionType;
import com.architecture.hexagonal.infrastructure.inbox.mapper.CreateUserCommandFromInboxMapper;
import com.architecture.hexagonal.infrastructure.inbox.mapper.DeleteUserCommandFromInboxMapper;
import com.architecture.hexagonal.infrastructure.inbox.mapper.UpdateUserCommandFromInboxMapper;
import com.architecture.hexagonal.infrastructure.inbox.message.InboxMessage;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class InboxProcessServiceTestIT {

  @Mock private CreateUserUseCaseImpl createUserUseCaseImpl;
  @Mock private UpdateUserUseCaseImpl updateUserUseCaseImpl;
  @Mock private DeleteUserUseCaseImpl deleteUserUseCaseImpl;

  @Spy
  private CreateUserCommandFromInboxMapper createUserCommandFromInboxMapper =
      Mappers.getMapper(CreateUserCommandFromInboxMapper.class);

  @Spy
  private UpdateUserCommandFromInboxMapper updateUserCommandFromInboxMapper =
      Mappers.getMapper(UpdateUserCommandFromInboxMapper.class);

  @Spy
  private DeleteUserCommandFromInboxMapper deleteUserCommandFromInboxMapper =
      Mappers.getMapper(DeleteUserCommandFromInboxMapper.class);

  private InboxProcessService inboxProcessService;

  @BeforeEach
  void setUp() {
    inboxProcessService =
        new InboxProcessService(
            createUserUseCaseImpl,
            updateUserUseCaseImpl,
            deleteUserUseCaseImpl,
            createUserCommandFromInboxMapper,
            updateUserCommandFromInboxMapper,
            deleteUserCommandFromInboxMapper);
  }

  @Test
  void processShouldDispatchCreateCommandFromStoredPayload() {
    final UserCreatedData userCreatedData = new UserCreatedData();
    userCreatedData.setName("Inbox User");
    userCreatedData.setEmail("inbox@example.com");

    final Inbox inbox =
        InboxTestDataBuilder.<Object>builder()
            .payload(
                PayloadVoTestDataBuilder.<Object>builder()
                    .data(userCreatedData)
                    .build()
                    .payloadVo())
            .action(ActionType.UserActionType.USER_CREATED.getActionType())
            .build()
            .inbox();

    inboxProcessService.process(inbox);

    final ArgumentCaptor<CreateUserCommand> commandCaptor =
        ArgumentCaptor.forClass(CreateUserCommand.class);
    Mockito.verify(createUserUseCaseImpl).execute(commandCaptor.capture());
    Assertions.assertThat(commandCaptor.getValue().name()).isEqualTo("Inbox User");
    Assertions.assertThat(commandCaptor.getValue().email()).isEqualTo("inbox@example.com");
  }

  @Test
  void processShouldDispatchUpdateCommandFromStoredPayload() {
    final UUID userId = UUID.randomUUID();
    final UserUpdatedData userUpdatedData = new UserUpdatedData();
    userUpdatedData.setUserId(userId);
    userUpdatedData.setName("Updated User");
    userUpdatedData.setEmail("updated@example.com");

    final Inbox inbox =
        InboxTestDataBuilder.<Object>builder()
            .payload(
                PayloadVoTestDataBuilder.<Object>builder()
                    .data(userUpdatedData)
                    .build()
                    .payloadVo())
            .action(ActionType.UserActionType.USER_UPDATED.getActionType())
            .build()
            .inbox();

    inboxProcessService.process(inbox);

    final ArgumentCaptor<UpdateUserCommand> commandCaptor =
        ArgumentCaptor.forClass(UpdateUserCommand.class);
    Mockito.verify(updateUserUseCaseImpl).execute(commandCaptor.capture());
    Assertions.assertThat(commandCaptor.getValue().userId()).isEqualTo(userId);
    Assertions.assertThat(commandCaptor.getValue().name()).isEqualTo("Updated User");
    Assertions.assertThat(commandCaptor.getValue().email()).isEqualTo("updated@example.com");
  }

  @Test
  void processShouldDispatchDeleteCommandFromStoredPayload() {
    final UUID userId = UUID.randomUUID();
    final UserDeletedData userDeletedData = new UserDeletedData();
    userDeletedData.setUserId(userId);

    final Inbox inbox =
        InboxTestDataBuilder.<Object>builder()
            .payload(
                PayloadVoTestDataBuilder.<Object>builder()
                    .data(userDeletedData)
                    .build()
                    .payloadVo())
            .action(ActionType.UserActionType.USER_DELETED.getActionType())
            .build()
            .inbox();

    inboxProcessService.process(inbox);

    final ArgumentCaptor<DeleteUserCommand> commandCaptor =
        ArgumentCaptor.forClass(DeleteUserCommand.class);
    Mockito.verify(deleteUserUseCaseImpl).execute(commandCaptor.capture());
    Assertions.assertThat(commandCaptor.getValue().userId()).isEqualTo(userId);
  }

  @Test
  void processShouldRejectUnsupportedUserAction() {
    final Inbox inbox =
        InboxTestDataBuilder.<Object>builder()
            .payload(
                PayloadVoTestDataBuilder.<Object>builder()
                    .data(new UserCreatedData())
                    .build()
                    .payloadVo())
            .action("UNKNOWN_ACTION")
            .build()
            .inbox();

    Assertions.assertThatThrownBy(() -> inboxProcessService.process(inbox))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining(InboxMessage.UNSUPPORTED_USER_ACTION + "UNKNOWN_ACTION");

    Mockito.verifyNoInteractions(createUserUseCaseImpl, updateUserUseCaseImpl, deleteUserUseCaseImpl);
  }
}
