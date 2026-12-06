package com.architecture.hexagonal.application.integration.usecase.user.command.create.impl;

import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionWriteBoundary;
import com.architecture.hexagonal.application.databuilder.model.command.user.CreateUserInputTestDataBuilder;
import com.architecture.hexagonal.application.usecase.user.command.create.impl.CreateUserUseCaseImpl;
import com.architecture.hexagonal.domain.port.out.configuration.EmailConfigurationPort;
import com.architecture.hexagonal.domain.port.out.event.EventPublisher;
import com.architecture.hexagonal.domain.port.out.repository.user.UserRepositoryReadPort;
import com.architecture.hexagonal.domain.port.out.repository.user.UserRepositoryWritePort;
import com.architecture.hexagonal.application.service.email.impl.EmailServiceImpl;
import com.architecture.hexagonal.application.service.user.impl.UserServiceImpl;
import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.domain.model.event.user.UserCreatedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserDeletedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserUpdatedEvent;
import com.architecture.hexagonal.domain.databuilder.model.vo.email.EmailBlockRulesVoTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.entity.user.UserTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.model.vo.email.EmailVo;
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
class CreateUserUseCaseImplTestIT {

  @Mock private UserRepositoryReadPort userRepositoryReadPort;
  @Mock private UserRepositoryWritePort userRepositoryWritePort;
  @Mock private EventPublisher<UserCreatedEvent> userCreatedEventPublisher;
  @Mock private EventPublisher<UserDeletedEvent> userDeletedEventPublisher;
  @Mock private EventPublisher<UserUpdatedEvent> userUpdatedEventPublisher;
  @Mock private EmailConfigurationPort emailConfigurationPort;
  @Mock private UserServiceImpl userServiceImplMock;
  @Mock private EmailServiceImpl emailServiceImplMock;

  @Spy private SpyTransactionWriteBoundary transactionWriteBoundary =
      new SpyTransactionWriteBoundary();

  @InjectMocks private EmailServiceImpl emailServiceImpl;
  @InjectMocks private CreateUserUseCaseImpl createUserUseCaseImpl;

  @Test
  void createUserUseCaseShouldReturnCreatedUserWhenCommandIsExecuted() {
    final CreateUserCommand command =
        CreateUserInputTestDataBuilder.builder().build().createUserInput();
    final User user = UserTestDataBuilder.builder().build().user();
    final UserServiceImpl userServiceImpl =
        new UserServiceImpl(
            userRepositoryReadPort,
            userRepositoryWritePort,
            userCreatedEventPublisher,
            userDeletedEventPublisher,
            userUpdatedEventPublisher);

    Mockito.when(emailConfigurationPort.getBlockedRules())
        .thenReturn(EmailBlockRulesVoTestDataBuilder.builder().build().emailBlockRulesVo());
    Mockito.when(emailServiceImplMock.isEmailBlocked(ArgumentMatchers.any(EmailVo.class)))
        .thenAnswer(
            AdditionalAnswers.answer(
                (EmailVo email) -> emailServiceImpl.isEmailBlocked(email)));
    Mockito.when(userRepositoryWritePort.saveUser(ArgumentMatchers.any(User.class)))
        .thenReturn(user);
    Mockito.when(userServiceImplMock.createUser(ArgumentMatchers.any(User.class)))
        .thenAnswer(
            AdditionalAnswers.answer((User candidate) -> userServiceImpl.createUser(candidate)));
    final User result = createUserUseCaseImpl.execute(command);

    AssertionsForClassTypes.assertThat(result).isSameAs(user);
    Mockito.verify(transactionWriteBoundary).execute(ArgumentMatchers.any());
    Mockito.verify(emailServiceImplMock).isEmailBlocked(ArgumentMatchers.any(EmailVo.class));
    Mockito.verify(userServiceImplMock).createUser(ArgumentMatchers.any(User.class));
    Mockito.verify(userRepositoryWritePort).saveUser(ArgumentMatchers.any(User.class));
    Mockito.verify(userCreatedEventPublisher)
        .publish(ArgumentMatchers.any(UserCreatedEvent.class));
  }
}
