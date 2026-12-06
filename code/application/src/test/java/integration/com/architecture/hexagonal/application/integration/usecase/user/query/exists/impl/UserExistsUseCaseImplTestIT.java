package com.architecture.hexagonal.application.integration.usecase.user.query.exists.impl;

import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionReadBoundary;
import com.architecture.hexagonal.application.databuilder.model.query.user.UserExistsInputTestDataBuilder;
import com.architecture.hexagonal.application.service.user.impl.UserServiceImpl;
import com.architecture.hexagonal.application.usecase.user.query.exists.impl.UserExistsUseCaseImpl;
import com.architecture.hexagonal.domain.databuilder.model.entity.user.UserTestDataBuilder;
import com.architecture.hexagonal.domain.model.event.user.UserCreatedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserDeletedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserUpdatedEvent;
import com.architecture.hexagonal.domain.port.out.event.EventPublisher;
import com.architecture.hexagonal.domain.port.out.repository.user.UserRepositoryReadPort;
import com.architecture.hexagonal.domain.port.out.repository.user.UserRepositoryWritePort;
import com.architecture.hexagonal.application.model.query.user.UserExistsQuery;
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
class UserExistsUseCaseImplTestIT {

  @Mock private UserRepositoryReadPort userRepositoryReadPort;
  @Mock private UserRepositoryWritePort userRepositoryWritePort;
  @Mock private EventPublisher<UserCreatedEvent> userCreatedEventPublisher;
  @Mock private EventPublisher<UserDeletedEvent> userDeletedEventPublisher;
  @Mock private EventPublisher<UserUpdatedEvent> userUpdatedEventPublisher;

  @Spy private SpyTransactionReadBoundary transactionReadBoundary =
      new SpyTransactionReadBoundary();

  private UserExistsUseCaseImpl userExistsUseCaseImpl;

  @BeforeEach
  void setUp() {
    final UserServiceImpl userServiceImpl =
        new UserServiceImpl(
            userRepositoryReadPort,
            userRepositoryWritePort,
            userCreatedEventPublisher,
            userDeletedEventPublisher,
            userUpdatedEventPublisher);
    userExistsUseCaseImpl = new UserExistsUseCaseImpl(transactionReadBoundary, userServiceImpl);
  }

  @Test
  void userExistsUseCaseShouldExecuteQueryWhenQueryIsExecuted() {
    final UserExistsQuery query =
        UserExistsInputTestDataBuilder.builder().build().userExistsInput();
    Mockito.when(userRepositoryReadPort.findUserById(query.userId()))
        .thenReturn(
            Optional.of(
                UserTestDataBuilder.builder().userId(query.userId()).build().user()));

    final Void result = userExistsUseCaseImpl.query(query);

    Assertions.assertThat(result).isNull();
    Mockito.verify(transactionReadBoundary).execute(ArgumentMatchers.any());
    Mockito.verify(userRepositoryReadPort).findUserById(query.userId());
  }
}
