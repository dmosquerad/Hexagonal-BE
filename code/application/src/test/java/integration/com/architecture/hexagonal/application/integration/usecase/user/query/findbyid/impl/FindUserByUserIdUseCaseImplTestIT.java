package com.architecture.hexagonal.application.integration.usecase.user.query.findbyid.impl;

import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionReadBoundary;
import com.architecture.hexagonal.application.databuilder.model.query.user.FindUserByUserIdInputTestDataBuilder;
import com.architecture.hexagonal.application.usecase.user.query.findbyid.impl.FindUserByUserIdUseCaseImpl;
import com.architecture.hexagonal.domain.port.out.repository.user.UserRepositoryReadPort;
import com.architecture.hexagonal.domain.port.out.repository.user.UserRepositoryWritePort;
import com.architecture.hexagonal.domain.port.out.event.EventPublisher;
import com.architecture.hexagonal.application.service.user.UserService;
import com.architecture.hexagonal.application.service.user.impl.UserServiceImpl;
import com.architecture.hexagonal.application.model.query.user.FindUserByUserIdQuery;
import com.architecture.hexagonal.domain.databuilder.model.entity.user.UserTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.model.event.user.UserCreatedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserDeletedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserUpdatedEvent;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.assertj.core.api.AssertionsForClassTypes;
import org.mockito.AdditionalAnswers;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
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
  @Mock private UserService userService;

  @Spy private SpyTransactionReadBoundary transactionReadBoundary =
      new SpyTransactionReadBoundary();

  @InjectMocks private UserServiceImpl userServiceImpl;
  @InjectMocks private FindUserByUserIdUseCaseImpl findUserByUserIdUseCase;

  @Test
  void findUserByUserIdUseCaseShouldReturnUserWhenQueryIsExecuted() {
    final FindUserByUserIdQuery query =
        FindUserByUserIdInputTestDataBuilder.builder().build().findUserByUserIdInput();
    final User user =
        UserTestDataBuilder.builder().userId(query.userId()).build().user();

    Mockito.when(userRepositoryReadPort.findUserById(query.userId()))
        .thenReturn(Optional.of(user));
    Mockito.when(userService.findUserById(query.userId()))
        .thenAnswer(
            AdditionalAnswers.answer(
                (UUID userId) -> userServiceImpl.findUserById(userId)));

    final User result = findUserByUserIdUseCase.handle(query);

    AssertionsForClassTypes.assertThat(result).isSameAs(user);
    Mockito.verify(transactionReadBoundary).execute(ArgumentMatchers.any());
    Mockito.verify(userService).findUserById(query.userId());
    Mockito.verify(userRepositoryReadPort).findUserById(query.userId());
  }
}
