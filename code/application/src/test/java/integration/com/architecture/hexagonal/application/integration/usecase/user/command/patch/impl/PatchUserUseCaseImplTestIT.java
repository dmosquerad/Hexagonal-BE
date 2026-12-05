package com.architecture.hexagonal.application.integration.usecase.user.command.patch.impl;

import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionWriteBoundary;
import com.architecture.hexagonal.application.databuilder.model.command.user.PatchUserInputTestDataBuilder;
import com.architecture.hexagonal.application.usecase.user.command.patch.impl.PatchUserUseCaseImpl;
import com.architecture.hexagonal.domain.port.out.configuration.EmailConfigurationPort;
import com.architecture.hexagonal.domain.port.out.event.EventPublisher;
import com.architecture.hexagonal.domain.port.out.repository.user.UserRepositoryReadPort;
import com.architecture.hexagonal.domain.port.out.repository.user.UserRepositoryWritePort;
import com.architecture.hexagonal.application.service.email.EmailService;
import com.architecture.hexagonal.application.service.email.impl.EmailServiceImpl;
import com.architecture.hexagonal.application.service.user.UserService;
import com.architecture.hexagonal.application.service.user.impl.UserServiceImpl;
import com.architecture.hexagonal.application.model.command.user.PatchUserCommand;
import com.architecture.hexagonal.domain.model.event.user.UserUpdatedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserCreatedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserDeletedEvent;
import com.architecture.hexagonal.domain.databuilder.model.entity.user.UserTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.email.EmailBlockRulesVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.model.vo.email.EmailVo;
import java.util.Optional;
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
class PatchUserUseCaseImplTestIT {

  @Mock private UserRepositoryReadPort userRepositoryReadPort;
  @Mock private UserRepositoryWritePort userRepositoryWritePort;
  @Mock private EventPublisher<UserCreatedEvent> userCreatedEventPublisher;
  @Mock private EventPublisher<UserDeletedEvent> userDeletedEventPublisher;
  @Mock private EventPublisher<UserUpdatedEvent> userUpdatedEventPublisher;
  @Mock private EmailConfigurationPort emailConfigurationPort;
  @Mock private UserService userService;
  @Mock private EmailService emailService;

  @Spy private SpyTransactionWriteBoundary transactionWriteBoundary =
      new SpyTransactionWriteBoundary();

  @InjectMocks private EmailServiceImpl emailServiceImpl;
  @InjectMocks private PatchUserUseCaseImpl patchUserUseCase;

  @Test
  void patchUserUseCaseShouldReturnPatchedUserWhenCommandIsExecuted() {
    final PatchUserCommand command =
        PatchUserInputTestDataBuilder.builder().build().patchUserInput();
    final UserServiceImpl userServiceImpl =
        new UserServiceImpl(
            userRepositoryReadPort,
            userRepositoryWritePort,
            userCreatedEventPublisher,
            userDeletedEventPublisher,
            userUpdatedEventPublisher);
    Mockito.when(emailConfigurationPort.getBlockedRules())
        .thenReturn(EmailBlockRulesVoTestDataBuilder.builder().build().emailBlockRulesVo());
    Mockito.when(
            emailService.isEmailBlocked(
                ArgumentMatchers.any(EmailVo.class)))
        .thenAnswer(
            AdditionalAnswers.answer(
                (EmailVo email) -> emailServiceImpl.isEmailBlocked(email)));
    Mockito.when(userService.patchUser(ArgumentMatchers.any(User.class)))
        .thenAnswer(
            AdditionalAnswers.answer((User user) -> userServiceImpl.patchUser(user)));
    Mockito.when(userRepositoryWritePort.saveUser(ArgumentMatchers.any(User.class)))
        .thenAnswer(AdditionalAnswers.returnsFirstArg());
    final User existingUser =
        UserTestDataBuilder.builder()
            .userId(command.userId())
            .build()
            .user();
    Mockito.when(userRepositoryReadPort.findUserById(command.userId()))
        .thenReturn(Optional.of(existingUser));

    final User result = patchUserUseCase.execute(command);

    AssertionsForClassTypes.assertThat(result.userId()).isEqualTo(command.userId());
    Mockito.verify(transactionWriteBoundary).execute(ArgumentMatchers.any());
    AssertionsForClassTypes.assertThat(result.name()).isEqualTo(command.name());
    AssertionsForClassTypes.assertThat(result.email().getEmail()).isEqualTo(command.email());
    Mockito.verify(emailService)
        .isEmailBlocked(ArgumentMatchers.any(EmailVo.class));
    Mockito.verify(userService).patchUser(ArgumentMatchers.any(User.class));
    Mockito.verify(userRepositoryReadPort).findUserById(command.userId());
    Mockito.verify(userRepositoryWritePort).saveUser(ArgumentMatchers.any(User.class));
    Mockito.verify(userUpdatedEventPublisher)
        .publish(ArgumentMatchers.any(UserUpdatedEvent.class));
  }
}
