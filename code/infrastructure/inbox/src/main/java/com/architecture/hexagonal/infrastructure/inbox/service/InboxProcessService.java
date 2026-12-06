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
import com.architecture.hexagonal.domain.model.entity.inbox.Inbox;
import com.architecture.hexagonal.domain.model.vo.payload.ActionType;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.port.out.inbox.InboxProcess;
import com.architecture.hexagonal.infrastructure.inbox.mapper.CreateUserCommandFromInboxMapper;
import com.architecture.hexagonal.infrastructure.inbox.mapper.DeleteUserCommandFromInboxMapper;
import com.architecture.hexagonal.infrastructure.inbox.mapper.UpdateUserCommandFromInboxMapper;
import com.architecture.hexagonal.infrastructure.inbox.message.InboxMessage;
import jakarta.annotation.PostConstruct;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

@Service
@RequiredArgsConstructor
public class InboxProcessService implements InboxProcess {

  private final CreateUserUseCaseImpl createUserUseCaseImpl;
  private final UpdateUserUseCaseImpl updateUserUseCaseImpl;
  private final DeleteUserUseCaseImpl deleteUserUseCaseImpl;
  private final CreateUserCommandFromInboxMapper createUserCommandFromInboxMapper;
  private final UpdateUserCommandFromInboxMapper updateUserCommandFromInboxMapper;
  private final DeleteUserCommandFromInboxMapper deleteUserCommandFromInboxMapper;

  @PostConstruct
  void validateAggregateHandlers() {
    final Set<AggregateTypeVo> missingAggregateTypes =
        Arrays.stream(AggregateTypeVo.values())
            .filter(type -> !aggregateHandlers().containsKey(type))
            .collect(Collectors.toSet());

    if (!CollectionUtils.isEmpty(missingAggregateTypes)) {
      throw new IllegalStateException(
          InboxMessage.UNSUPPORTED_AGGREGATE_TYPE + missingAggregateTypes);
    }
  }

  @Override
  public void process(final @NonNull Inbox inbox) {
    final Consumer<Inbox> handler = aggregateHandlers().get(inbox.aggregateType());
    if (Objects.isNull(handler)) {
      throw new IllegalArgumentException(
          InboxMessage.UNSUPPORTED_AGGREGATE_TYPE + inbox.aggregateType());
    }
    handler.accept(inbox);
  }

  Map<AggregateTypeVo, Consumer<Inbox>> aggregateHandlers() {
    return Map.of(AggregateTypeVo.USER, this::processUserInbox);
  }

  private void processUserInbox(final @NonNull Inbox inbox) {
    final Consumer<Inbox> handler = userActionHandlers().get(inbox.action());
    if (Objects.isNull(handler)) {
      throw new IllegalArgumentException(InboxMessage.UNSUPPORTED_USER_ACTION + inbox.action());
    }
    handler.accept(inbox);
  }

  private Map<String, Consumer<Inbox>> userActionHandlers() {
    return Map.of(
        ActionType.UserActionType.USER_CREATED.getActionType(),
            inbox -> {
              if (inbox.payload().data() instanceof UserCreatedData userCreatedData) {
                final CreateUserCommand command =
                    createUserCommandFromInboxMapper.toCreateUserCommand(userCreatedData);
                createUserUseCaseImpl.execute(command);
              }
            },
        ActionType.UserActionType.USER_UPDATED.getActionType(),
            inbox -> {
              if (inbox.payload().data() instanceof UserUpdatedData userUpdatedData) {
                final UpdateUserCommand command =
                    updateUserCommandFromInboxMapper.toUpdateUserCommand(userUpdatedData);
                updateUserUseCaseImpl.execute(command);
              }
            },
        ActionType.UserActionType.USER_DELETED.getActionType(),
            inbox -> {
              if (inbox.payload().data() instanceof UserDeletedData userDeletedData) {
                final DeleteUserCommand command =
                    deleteUserCommandFromInboxMapper.toDeleteUserCommand(userDeletedData);
                deleteUserUseCaseImpl.execute(command);
              }
            });
  }
}
