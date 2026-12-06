package com.architecture.hexagonal.application.integration.usecase.user.query.findbyid.impl;

import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionReadBoundary;
import com.architecture.hexagonal.application.databuilder.model.query.user.FindUserByUserIdInputTestDataBuilder;
import com.architecture.hexagonal.application.service.user.impl.UserServiceImpl;
import com.architecture.hexagonal.application.usecase.user.query.findbyid.impl.FindUserByUserIdUseCaseImpl;
import com.architecture.hexagonal.domain.databuilder.model.entity.user.UserTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.model.event.user.UserCreatedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserDeletedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserUpdatedEvent;
import com.architecture.hexagonal.domain.port.out.event.EventPublisher;
import com.architecture.hexagonal.domain.port.out.repository.user.UserRepositoryReadPort;
import com.architecture.hexagonal.domain.port.out.repository.user.UserRepositoryWritePort;
import com.architecture.hexagonal.application.model.query.user.FindUserByUserIdQuery;
import java.util.Optional;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FindUserByUserIdUseCaseImplTestIT {

  @Mock private UserRepositoryReadPort userRepositoryReadPort;
  @Mock private UserRepositoryWritePort userRepositoryWritePort;
  @Mock private EventPublisher<UserCreatedEvent> userCreatedEventPublisher;
  @Mock private EventPublisher<UserDeletedEvent> userDeletedEventPublisher;
  @Mock private EventPublisher<UserUpdatedEvent> userUpdatedEventPublisher;

  @Spy private SpyTransactionReadBoundary transactionReadBoundary =
      new SpyTransactionReadBoundary();

  private FindUserByUserIdUseCaseImpl findUserByUserIdUseCaseImpl;

  @BeforeEach
  void setUp() {
    final UserServiceImpl userServiceImpl =
        new UserServiceImpl(
            userRepositoryReadPort,
            userRepositoryWritePort,
            userCreatedEventPublisher,
            userDeletedEventPublisher,
            userUpdatedEventPublisher);
    findUserByUserIdUseCaseImpl =
        new FindUserByUserIdUseCaseImpl(transactionReadBoundary, userServiceImpl);
  }

  @Test
  void findUserByUserIdUseCaseShouldReturnUserWhenQueryIsExecuted() {
    final FindUserByUserIdQuery query =
        FindUserByUserIdInputTestDataBuilder.builder().build().findUserByUserIdInput();
    final User user =
        UserTestDataBuilder.builder().userId(query.userId()).build().user();

    Mockito.when(userRepositoryReadPort.findUserById(query.userId()))
        .thenReturn(Optional.of(user));

    final User result = findUserByUserIdUseCaseImpl.query(query);

    Assertions.assertThat(result).isSameAs(user);
    Mockito.verify(transactionReadBoundary).execute(ArgumentMatchers.any());
    Mockito.verify(userRepositoryReadPort).findUserById(query.userId());
  }
}
