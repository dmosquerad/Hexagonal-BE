package com.architecture.hexagonal.application.integration.usecase.user.command.update.impl;

import com.architecture.hexagonal.application.mapper.user.UserEventMapperImpl;
import com.architecture.hexagonal.application.mapper.user.UserEventMapper;
import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionWriteBoundary;
import com.architecture.hexagonal.application.databuilder.model.command.user.UpdateUserInputTestDataBuilder;
import com.architecture.hexagonal.application.usecase.user.command.update.impl.UpdateUserUseCaseImpl;
import com.architecture.hexagonal.domain.port.out.configuration.EmailConfigurationPort;
import com.architecture.hexagonal.domain.port.out.event.EventPublisher;
import com.architecture.hexagonal.domain.port.out.repository.user.UserRepositoryReadPort;
import com.architecture.hexagonal.domain.port.out.repository.user.UserRepositoryWritePort;
import com.architecture.hexagonal.application.service.email.impl.EmailServiceImpl;
import com.architecture.hexagonal.application.service.user.impl.UserServiceImpl;
import com.architecture.hexagonal.application.model.command.user.UpdateUserCommand;
import com.architecture.hexagonal.domain.model.event.user.UserUpdatedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserCreatedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserDeletedEvent;
import com.architecture.hexagonal.domain.databuilder.model.entity.user.UserTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.email.EmailBlockRulesVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.user.User;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.assertj.core.api.AssertionsForClassTypes;
import org.mockito.AdditionalAnswers;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig(
    {UpdateUserUseCaseImpl.class, EmailServiceImpl.class, UserServiceImpl.class,
      UserEventMapperImpl.class, SpyTransactionWriteBoundary.class})
class UpdateUserUseCaseImplTestIT {

  @MockitoBean private UserRepositoryReadPort userRepositoryReadPort;
  @MockitoBean private UserRepositoryWritePort userRepositoryWritePort;
  @MockitoBean private EventPublisher<UserCreatedEvent> userCreatedEventPublisher;
  @MockitoBean private EventPublisher<UserDeletedEvent> userDeletedEventPublisher;
  @MockitoBean private EventPublisher<UserUpdatedEvent> userUpdatedEventPublisher;
  @MockitoBean private EmailConfigurationPort emailConfigurationPort;
  @MockitoSpyBean private SpyTransactionWriteBoundary transactionWriteBoundary;
  @MockitoSpyBean private UserEventMapper userEventMapper;
  @Autowired private UpdateUserUseCaseImpl updateUserUseCaseImpl;

  @Test
  void updateUserUseCaseShouldReturnUpdatedUserWhenCommandIsExecuted() {
    final UpdateUserCommand command =
        UpdateUserInputTestDataBuilder.builder().build().updateUserInput();
    Mockito.when(emailConfigurationPort.getBlockedRules())
        .thenReturn(EmailBlockRulesVoTestDataBuilder.builder().build().emailBlockRulesVo());
    Mockito.when(userRepositoryWritePort.saveUser(ArgumentMatchers.any(User.class)))
        .thenAnswer(AdditionalAnswers.returnsFirstArg());
    Mockito.when(userRepositoryReadPort.findUserById(command.userId()))
        .thenReturn(
            Optional.of(
                UserTestDataBuilder.builder().userId(command.userId()).build().user()));

    final User result = updateUserUseCaseImpl.execute(command);

    AssertionsForClassTypes.assertThat(result.userId()).isEqualTo(command.userId());
    Mockito.verify(transactionWriteBoundary).execute(ArgumentMatchers.any());
    AssertionsForClassTypes.assertThat(result.name()).isEqualTo(command.name());
    AssertionsForClassTypes.assertThat(result.email().getEmail())
        .isEqualTo(command.email().getEmail());
    Mockito.verify(emailConfigurationPort).getBlockedRules();
    Mockito.verify(userRepositoryReadPort).findUserById(command.userId());
    Mockito.verify(userRepositoryWritePort).saveUser(ArgumentMatchers.any(User.class));
    Mockito.verify(userEventMapper).toUserUpdatedEvent(result);
    Mockito.verify(userUpdatedEventPublisher)
        .publish(ArgumentMatchers.any(UserUpdatedEvent.class));
  }
}
