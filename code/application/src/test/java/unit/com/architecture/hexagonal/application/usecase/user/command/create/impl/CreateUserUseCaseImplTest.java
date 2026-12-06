package com.architecture.hexagonal.application.usecase.user.command.create.impl;

import com.architecture.hexagonal.application.databuilder.model.command.user.CreateUserInputTestDataBuilder;
import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionWriteBoundary;
import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.application.service.email.impl.EmailServiceImpl;
import com.architecture.hexagonal.application.service.user.impl.UserServiceImpl;
import com.architecture.hexagonal.domain.databuilder.model.entity.user.UserTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.email.EmailVoTestDataBuilder;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.exception.InvalidValueException;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.model.vo.email.EmailVo;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionWriteBoundary;
import java.util.function.Supplier;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CreateUserUseCaseImplTest {

  @Mock private UserServiceImpl userServiceImpl;

  @Mock private EmailServiceImpl emailServiceImpl;

  @Spy private TransactionWriteBoundary transactionBoundary = new SpyTransactionWriteBoundary();

  private CreateUserUseCaseImpl createUserUseCaseImpl;

  @BeforeEach
  void setUp() {
    createUserUseCaseImpl =
        new CreateUserUseCaseImpl(transactionBoundary, emailServiceImpl, userServiceImpl);
  }

  @Test
  void applyShouldReturnCreatedUserWhenCommandIsExecuted() {
    final CreateUserCommand command =
        CreateUserInputTestDataBuilder.builder().build().createUserInput();
    final User input = UserTestDataBuilder.builder().userId(null).build().user();
    final User user = UserTestDataBuilder.builder().build().user();
    Mockito.when(userServiceImpl.createUser(input)).thenReturn(user);

    final User result = createUserUseCaseImpl.execute(command);

    AssertionsForClassTypes.assertThat(result).isSameAs(user);
    Mockito.verify(emailServiceImpl).isEmailBlocked(input.email());
    Mockito.verify(userServiceImpl).createUser(input);
    Mockito.verify(transactionBoundary).execute(Mockito.<Supplier<User>>any());
  }

  @Test
  void applyShouldRejectBlockedEmailBeforeCreatingUser() {
    final String email = "blocked@example.com";
    final CreateUserCommand command =
        CreateUserInputTestDataBuilder.builder().email(email).build().createUserInput();
    final EmailVo emailVo = EmailVoTestDataBuilder.builder().username("blocked").build().emailVo();
    Mockito.when(emailServiceImpl.isEmailBlocked(emailVo)).thenReturn(true);

    AssertionsForClassTypes.assertThatThrownBy(() -> createUserUseCaseImpl.execute(command))
        .isInstanceOf(InvalidValueException.class)
        .hasMessage(ExceptionMessage.EMAIL_NO_ALLOWED_MESSAGE + email);

    Mockito.verifyNoInteractions(userServiceImpl);
  }
}
