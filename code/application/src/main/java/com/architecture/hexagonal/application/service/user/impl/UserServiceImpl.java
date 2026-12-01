package com.architecture.hexagonal.application.service.user.impl;

import com.architecture.hexagonal.application.mapper.user.UserCreatedEventMapper;
import com.architecture.hexagonal.application.mapper.user.UserDeletedEventMapper;
import com.architecture.hexagonal.application.mapper.user.UserUpdatedEventMapper;
import com.architecture.hexagonal.application.logging.ApplicationLogMessage;
import com.architecture.hexagonal.application.service.user.UserService;
import com.architecture.hexagonal.domain.annotation.ApplicationService;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.exception.ResourceNotFoundException;
import com.architecture.hexagonal.domain.model.criteria.user.UserEmailCriteria;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.model.event.user.UserCreatedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserDeletedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserUpdatedEvent;
import com.architecture.hexagonal.domain.model.vo.email.EmailVo;
import com.architecture.hexagonal.domain.model.vo.exception.FailureType;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationResultVo;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationVo;
import com.architecture.hexagonal.domain.port.out.event.EventPublisher;
import com.architecture.hexagonal.domain.port.out.repository.user.UserRepositoryReadPort;
import com.architecture.hexagonal.domain.port.out.repository.user.UserRepositoryWritePort;
import java.util.Objects;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

@ApplicationService
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {
  private final UserRepositoryReadPort userRepositoryReadPort;
  private final UserRepositoryWritePort userRepositoryWritePort;
  private final EventPublisher<UserCreatedEvent> userCreatedEventPublisher;
  private final EventPublisher<UserDeletedEvent> userDeletedEventPublisher;
  private final EventPublisher<UserUpdatedEvent> userUpdatedEventPublisher;

  @Override
  public User createUser(final @NonNull User user) {
    final User createdUser = userRepositoryWritePort.saveUser(user);
    final UserCreatedEvent event = UserCreatedEventMapper.INSTANCE.toUserCreatedEvent(createdUser);

    try {
      userCreatedEventPublisher.publish(event);
    } catch (final RuntimeException exception) {
      log.error(
          ApplicationLogMessage.EVENT_PUBLISH_FAILURE_LOG_MESSAGE,
          userCreatedEventPublisher.getClass().getSimpleName(),
          event.getClass().getSimpleName(),
          exception.getClass().getSimpleName());
    }
    return createdUser;
  }

  @Override
  public User deleteUser(final @NonNull UUID userUuid) {
    final User deletedUser =
        userRepositoryWritePort
            .deleteUser(userUuid)
            .orElseThrow(
                () ->
                    new ResourceNotFoundException(
                        ExceptionMessage.NOT_FOUND_DATA_MESSAGE + userUuid,
                        FailureType.NON_RETRYABLE));
    final UserDeletedEvent event = UserDeletedEventMapper.INSTANCE.toUserDeletedEvent(deletedUser);

    try {
      userDeletedEventPublisher.publish(event);
    } catch (final RuntimeException exception) {
      log.error(
          ApplicationLogMessage.EVENT_PUBLISH_FAILURE_LOG_MESSAGE,
          userDeletedEventPublisher.getClass().getSimpleName(),
          event.getClass().getSimpleName(),
          exception.getClass().getSimpleName());
    }
    return deletedUser;
  }

  @Override
  public void existsUser(final @NonNull UUID userUuid) {
    userRepositoryReadPort
        .findUserById(userUuid)
        .orElseThrow(
            () ->
                new ResourceNotFoundException(
                    ExceptionMessage.NOT_FOUND_DATA_MESSAGE + userUuid, FailureType.NON_RETRYABLE));
  }

  @Override
  public User findUserById(final @NonNull UUID userUuid) {
    return userRepositoryReadPort
        .findUserById(userUuid)
        .orElseThrow(
            () ->
                new ResourceNotFoundException(
                    ExceptionMessage.NOT_FOUND_DATA_MESSAGE + userUuid, FailureType.NON_RETRYABLE));
  }

  @Override
  public PaginationResultVo<User> getAllUsers(final @NonNull UserEmailCriteria userEmailCriteria) {
    return userRepositoryReadPort.getAllUsers(userEmailCriteria);
  }

  @Override
  public PaginationResultVo<User> getAllUsers(
      final @NonNull UserEmailCriteria userEmailCriteria,
      final @NonNull PaginationVo paginationVo) {
    return userRepositoryReadPort.getAllUsers(userEmailCriteria, paginationVo);
  }

  @Override
  public User patchUser(final @NonNull User user) {
    final UUID uuid = user.userId();
    final User currentUser =
        userRepositoryReadPort
            .findUserById(uuid)
            .orElseThrow(
                () ->
                    new ResourceNotFoundException(
                        ExceptionMessage.NOT_FOUND_DATA_MESSAGE + uuid, FailureType.NON_RETRYABLE));

    final EmailVo email = Objects.isNull(user.email()) ? currentUser.email() : user.email();

    final String name = StringUtils.isBlank(user.name()) ? currentUser.name() : user.name();
    final User updatedUser =
        userRepositoryWritePort.saveUser(
            User.builder().userId(uuid).name(name).email(email).build());

    publishUserUpdated(updatedUser);
    return updatedUser;
  }

  @Override
  public User updateUser(final @NonNull User user) {
    final UUID uuid = user.userId();
    userRepositoryReadPort
        .findUserById(uuid)
        .orElseThrow(
            () ->
                new ResourceNotFoundException(
                    ExceptionMessage.NOT_FOUND_DATA_MESSAGE + uuid, FailureType.NON_RETRYABLE));

    final User updatedUser = userRepositoryWritePort.saveUser(user);

    publishUserUpdated(updatedUser);
    return updatedUser;
  }

  private void publishUserUpdated(final User updatedUser) {
    final UserUpdatedEvent event = UserUpdatedEventMapper.INSTANCE.toUserUpdatedEvent(updatedUser);
    try {
      userUpdatedEventPublisher.publish(event);
    } catch (final RuntimeException exception) {
      log.error(
          ApplicationLogMessage.EVENT_PUBLISH_FAILURE_LOG_MESSAGE,
          userUpdatedEventPublisher.getClass().getSimpleName(),
          event.getClass().getSimpleName(),
          exception.getClass().getSimpleName());
    }
  }
}
