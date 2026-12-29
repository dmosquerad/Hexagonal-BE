package com.architecture.hexagonal.application.service.user.impl;

import com.architecture.hexagonal.application.mapper.user.UserEventMapper;
import com.architecture.hexagonal.domain.databuilder.model.criteria.user.UserEmailCriteriaTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.entity.user.UserTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.event.user.UserCreatedEventTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.event.user.UserDeletedEventTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.event.user.UserUpdatedEventTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.email.EmailBlockRulesVoTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.pagination.PaginationResultVoTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.pagination.PaginationVoTestDataBuilder;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.exception.ResourceNotFoundException;
import com.architecture.hexagonal.domain.model.criteria.user.UserEmailCriteria;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.model.event.user.UserCreatedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserDeletedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserUpdatedEvent;
import com.architecture.hexagonal.domain.model.vo.email.EmailBlockRulesVo;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationResultVo;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationVo;
import com.architecture.hexagonal.domain.port.out.event.EventPublisher;
import com.architecture.hexagonal.domain.port.out.repository.user.UserRepositoryReadPort;
import com.architecture.hexagonal.domain.port.out.repository.user.UserRepositoryWritePort;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.assertj.core.api.AssertionsForClassTypes;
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
class UserServiceImplTest {

  UserServiceImpl userServiceImpl;

  @Mock UserRepositoryWritePort userRepositoryWritePort;

  @Mock UserRepositoryReadPort userRepositoryReadPort;

  @Mock EventPublisher<UserCreatedEvent> userCreatedEventPublisher;
  @Mock EventPublisher<UserDeletedEvent> userDeletedEventPublisher;
  @Mock EventPublisher<UserUpdatedEvent> userUpdatedEventPublisher;
  @Spy UserEventMapper userEventMapper = Mappers.getMapper(UserEventMapper.class);

  @BeforeEach
  void setUp() {
    userServiceImpl =
        new UserServiceImpl(
            userRepositoryReadPort,
            userRepositoryWritePort,
            userCreatedEventPublisher,
            userDeletedEventPublisher,
            userUpdatedEventPublisher,
            userEventMapper);
  }

  @Test
  void createShouldCreateUserUserWhenEmailIsAllowed() {
    final User user = UserTestDataBuilder.builder().build().user();
    final User savedUser =
        UserTestDataBuilder.builder()
            .userId(UUID.fromString("9a3cc2bd-e1b4-451c-b807-637c0b927817"))
            .build()
            .user();

    Mockito.when(userRepositoryWritePort.saveUser(user)).thenReturn(savedUser);

    final User result = userServiceImpl.createUser(user);

    AssertionsForClassTypes.assertThat(result).usingRecursiveComparison().isEqualTo(savedUser);

    Mockito.verify(userRepositoryWritePort).saveUser(user);
    Mockito.verify(userEventMapper).toUserCreatedEvent(savedUser);
    final UserCreatedEvent expectedEvent =
        UserCreatedEventTestDataBuilder.builder()
            .userId(savedUser.userId())
            .name(savedUser.name())
            .description(savedUser.description())
            .email(savedUser.email().getEmail())
            .build()
            .userCreatedEvent();
    final ArgumentCaptor<UserCreatedEvent> eventCaptor =
        ArgumentCaptor.forClass(UserCreatedEvent.class);
    Mockito.verify(userCreatedEventPublisher).publish(eventCaptor.capture());
    AssertionsForClassTypes.assertThat(eventCaptor.getValue())
        .usingRecursiveComparison()
        .isEqualTo(expectedEvent);
  }

  @Test
  void createShouldReturnCreatedUserWhenEventPublisherFails() {
    final User user = UserTestDataBuilder.builder().build().user();
    Mockito.when(userRepositoryWritePort.saveUser(user)).thenReturn(user);
    Mockito.doThrow(new IllegalStateException())
        .when(userCreatedEventPublisher)
        .publish(Mockito.any(UserCreatedEvent.class));

    final User result = userServiceImpl.createUser(user);

    AssertionsForClassTypes.assertThat(result).isSameAs(user);
    Mockito.verify(userCreatedEventPublisher).publish(Mockito.any(UserCreatedEvent.class));
  }

  @Test
  void deleteShouldDeleteUserUserWhenUserExistsUser() {
    final User user = UserTestDataBuilder.builder().build().user();

    Mockito.when(userRepositoryWritePort.deleteUser(user.userId())).thenReturn(Optional.of(user));

    final User result = userServiceImpl.deleteUser(user.userId());

    AssertionsForClassTypes.assertThat(result).usingRecursiveComparison().isEqualTo(user);

    Mockito.verify(userRepositoryWritePort).deleteUser(user.userId());
    Mockito.verify(userEventMapper).toUserDeletedEvent(user);
    final UserDeletedEvent expectedEvent =
        UserDeletedEventTestDataBuilder.builder()
            .userId(user.userId())
            .name(user.name())
            .description(user.description())
            .email(user.email().getEmail())
            .build()
            .userDeletedEvent();
    Mockito.verify(userDeletedEventPublisher).publish(expectedEvent);
  }

  @Test
  void deleteUserShouldThrowResourceNotFoundExceptionWhenUserNotFound() {
    final User user = UserTestDataBuilder.builder().build().user();

    Mockito.when(userRepositoryWritePort.deleteUser(user.userId())).thenReturn(Optional.empty());

    AssertionsForClassTypes.assertThatThrownBy(() -> userServiceImpl.deleteUser(user.userId()))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage(ExceptionMessage.NOT_FOUND_DATA_MESSAGE + user.userId());

    Mockito.verify(userRepositoryWritePort).deleteUser(user.userId());
    Mockito.verifyNoInteractions(
        userCreatedEventPublisher, userDeletedEventPublisher, userUpdatedEventPublisher);
    Mockito.verifyNoInteractions(userEventMapper);
  }

  @Test
  void existsShouldNotThrowWhenUserExistsUser() {
    final User user = UserTestDataBuilder.builder().build().user();

    Mockito.when(userRepositoryReadPort.findUserById(user.userId())).thenReturn(Optional.of(user));

    userServiceImpl.existsUser(user.userId());

    Mockito.verify(userRepositoryReadPort).findUserById(user.userId());
  }

  @Test
  void existsUserShouldThrowResourceNotFoundExceptionWhenUserNotFound() {
    final User user = UserTestDataBuilder.builder().build().user();

    Mockito.when(userRepositoryReadPort.findUserById(user.userId())).thenReturn(Optional.empty());

    AssertionsForClassTypes.assertThatThrownBy(() -> userServiceImpl.existsUser(user.userId()))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage(ExceptionMessage.NOT_FOUND_DATA_MESSAGE + user.userId());

    Mockito.verify(userRepositoryReadPort).findUserById(user.userId());
  }

  @Test
  void findUserByIdShouldReturnUserWhenUserExistsUser() {
    final User user = UserTestDataBuilder.builder().build().user();

    Mockito.when(userRepositoryReadPort.findUserById(user.userId())).thenReturn(Optional.of(user));

    final User result = userServiceImpl.findUserById(user.userId());

    AssertionsForClassTypes.assertThat(result).usingRecursiveComparison().isEqualTo(user);

    Mockito.verify(userRepositoryReadPort).findUserById(user.userId());
  }

  @Test
  void findUserByIdShouldThrowResourceNotFoundExceptionWhenUserNotFound() {
    final User user = UserTestDataBuilder.builder().build().user();

    Mockito.when(userRepositoryReadPort.findUserById(user.userId())).thenReturn(Optional.empty());

    AssertionsForClassTypes.assertThatThrownBy(() -> userServiceImpl.findUserById(user.userId()))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage(ExceptionMessage.NOT_FOUND_DATA_MESSAGE + user.userId());

    Mockito.verify(userRepositoryReadPort).findUserById(user.userId());
  }

  @Test
  void getAllUsersShouldCallUnpaginatedRepositoryWhenPaginationIsNotProvided() {
    final List<User> users =
        Collections.singletonList(UserTestDataBuilder.builder().build().user());
    final UserEmailCriteria criteria =
        UserEmailCriteriaTestDataBuilder.builder().build().userEmailCriteria();
    final PaginationResultVo<User> expectedResult =
        PaginationResultVoTestDataBuilder.<User>builder().data(users).build().paginationResult();

    Mockito.when(userRepositoryReadPort.getAllUsers(criteria)).thenReturn(expectedResult);

    final PaginationResultVo<User> result = userServiceImpl.getAllUsers(criteria);

    AssertionsForClassTypes.assertThat(result).usingRecursiveComparison().isEqualTo(expectedResult);

    Mockito.verify(userRepositoryReadPort).getAllUsers(criteria);
  }

  @Test
  void getAllUsersShouldRejectNullPaginationInPaginatedOverload() {
    final UserEmailCriteria criteria =
        UserEmailCriteriaTestDataBuilder.builder().build().userEmailCriteria();

    AssertionsForClassTypes.assertThatThrownBy(() -> userServiceImpl.getAllUsers(criteria, null))
        .isInstanceOf(NullPointerException.class);

    Mockito.verifyNoInteractions(userRepositoryReadPort);
  }

  @Test
  void getAllUsersShouldReturnBlockedEmailUsersWhenBlockEmailIsTrue() {
    final User user = UserTestDataBuilder.builder().build().user();
    final List<User> users = Collections.singletonList(user);
    final PaginationVo paginationVo = PaginationVoTestDataBuilder.builder().build().paginationVo();
    final EmailBlockRulesVo blockedRules =
        EmailBlockRulesVoTestDataBuilder.builder()
            .host(Set.of("example"))
            .build()
            .emailBlockRulesVo();
    final UserEmailCriteria criteria =
        UserEmailCriteriaTestDataBuilder.builder()
            .host("")
            .blockEmail(true)
            .blockedRules(blockedRules)
            .build()
            .userEmailCriteria();
    final PaginationResultVo<User> expectedResult =
        PaginationResultVoTestDataBuilder.<User>builder().data(users).build().paginationResult();

    Mockito.when(userRepositoryReadPort.getAllUsers(criteria, paginationVo))
        .thenReturn(expectedResult);

    final PaginationResultVo<User> result = userServiceImpl.getAllUsers(criteria, paginationVo);

    AssertionsForClassTypes.assertThat(result.data()).usingRecursiveComparison().isEqualTo(users);

    Mockito.verify(userRepositoryReadPort).getAllUsers(criteria, paginationVo);
  }

  @Test
  void getAllUsersShouldReturnAllowedEmailUsersWhenBlockEmailIsFalse() {
    final User user = UserTestDataBuilder.builder().build().user();
    final List<User> users = Collections.singletonList(user);
    final PaginationVo paginationVo = PaginationVoTestDataBuilder.builder().build().paginationVo();
    final UserEmailCriteria criteria =
        UserEmailCriteriaTestDataBuilder.builder().host("").build().userEmailCriteria();
    final PaginationResultVo<User> expectedResult =
        PaginationResultVoTestDataBuilder.<User>builder().data(users).build().paginationResult();

    Mockito.when(userRepositoryReadPort.getAllUsers(criteria, paginationVo))
        .thenReturn(expectedResult);

    final PaginationResultVo<User> result = userServiceImpl.getAllUsers(criteria, paginationVo);

    AssertionsForClassTypes.assertThat(result.data()).usingRecursiveComparison().isEqualTo(users);

    Mockito.verify(userRepositoryReadPort).getAllUsers(criteria, paginationVo);
  }

  @Test
  void patchShouldPersistResolvedUserAndPublishPersistedResult() {
    final User user =
        UserTestDataBuilder.builder().description("Resolved description").build().user();
    final User persistedUser =
        UserTestDataBuilder.builder()
            .userId(user.userId())
            .name(user.name())
            .description("Persisted description")
            .email(user.email())
            .build()
            .user();
    Mockito.when(userRepositoryWritePort.saveUser(user)).thenReturn(persistedUser);

    final User result = userServiceImpl.patchUser(user);

    AssertionsForClassTypes.assertThat(result).isSameAs(persistedUser);
    Mockito.verifyNoInteractions(userRepositoryReadPort);
    Mockito.verify(userRepositoryWritePort).saveUser(user);
    Mockito.verify(userEventMapper).toUserUpdatedEvent(persistedUser);
    final ArgumentCaptor<UserUpdatedEvent> eventCaptor =
        ArgumentCaptor.forClass(UserUpdatedEvent.class);
    Mockito.verify(userUpdatedEventPublisher).publish(eventCaptor.capture());
    final UserUpdatedEvent expectedEvent =
        UserUpdatedEventTestDataBuilder.builder()
            .userId(persistedUser.userId())
            .name(persistedUser.name())
            .description(persistedUser.description())
            .email(persistedUser.email().getEmail())
            .build()
            .userUpdatedEvent();
    AssertionsForClassTypes.assertThat(eventCaptor.getValue())
        .usingRecursiveComparison()
        .isEqualTo(expectedEvent);
  }

  @Test
  void updateShouldUpdateUserUserWhenUserExistsUser() {
    final User currentUser =
        UserTestDataBuilder.builder().description("Existing description").build().user();
    final User user =
        UserTestDataBuilder.builder()
            .userId(currentUser.userId())
            .description("Updated description")
            .build()
            .user();

    Mockito.when(userRepositoryReadPort.findUserById(user.userId()))
        .thenReturn(Optional.of(currentUser));
    Mockito.when(userRepositoryWritePort.saveUser(user)).thenReturn(user);

    final User result = userServiceImpl.updateUser(user);

    AssertionsForClassTypes.assertThat(result).usingRecursiveComparison().isEqualTo(user);

    Mockito.verify(userRepositoryReadPort).findUserById(user.userId());
    Mockito.verify(userRepositoryWritePort).saveUser(user);
    Mockito.verify(userEventMapper).toUserUpdatedEvent(user);
    final UserUpdatedEvent expectedEvent =
        UserUpdatedEventTestDataBuilder.builder()
            .userId(user.userId())
            .name(user.name())
            .description(user.description())
            .email(user.email().getEmail())
            .build()
            .userUpdatedEvent();
    Mockito.verify(userUpdatedEventPublisher).publish(expectedEvent);
  }

  @Test
  void updateShouldPreserveDescriptionWhenRequestOmitsIt() {
    final User currentUser =
        UserTestDataBuilder.builder().description("Existing description").build().user();
    final User update =
        UserTestDataBuilder.builder().userId(currentUser.userId()).description(null).build().user();

    Mockito.when(userRepositoryReadPort.findUserById(currentUser.userId()))
        .thenReturn(Optional.of(currentUser));
    Mockito.when(userRepositoryWritePort.saveUser(currentUser)).thenReturn(currentUser);

    final User result = userServiceImpl.updateUser(update);

    AssertionsForClassTypes.assertThat(result.description()).isEqualTo(currentUser.description());
    Mockito.verify(userRepositoryWritePort).saveUser(currentUser);
    Mockito.verify(userEventMapper).toUserUpdatedEvent(currentUser);
    final ArgumentCaptor<UserUpdatedEvent> eventCaptor =
        ArgumentCaptor.forClass(UserUpdatedEvent.class);
    Mockito.verify(userUpdatedEventPublisher).publish(eventCaptor.capture());
    AssertionsForClassTypes.assertThat(eventCaptor.getValue().description())
        .isEqualTo(currentUser.description());
  }

  @Test
  void updateUserShouldThrowResourceNotFoundExceptionWhenUserNotFound() {
    final User user = UserTestDataBuilder.builder().build().user();

    Mockito.when(userRepositoryReadPort.findUserById(user.userId())).thenReturn(Optional.empty());

    AssertionsForClassTypes.assertThatThrownBy(() -> userServiceImpl.updateUser(user))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage(ExceptionMessage.NOT_FOUND_DATA_MESSAGE + user.userId());

    Mockito.verify(userRepositoryReadPort).findUserById(user.userId());
    Mockito.verifyNoInteractions(userRepositoryWritePort);
    Mockito.verifyNoInteractions(
        userCreatedEventPublisher, userDeletedEventPublisher, userUpdatedEventPublisher);
    Mockito.verifyNoInteractions(userEventMapper);
  }
}
