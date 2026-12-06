package com.architecture.hexagonal.application.usecase.user.command.update.impl;

import com.architecture.hexagonal.application.databuilder.model.command.user.UpdateUserInputTestDataBuilder;
import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionWriteBoundary;
import com.architecture.hexagonal.application.model.command.user.UpdateUserCommand;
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
class UpdateUserUseCaseImplTest {

  @Mock private UserServiceImpl userServiceImpl;

  @Mock private EmailServiceImpl emailServiceImpl;

  @Spy private TransactionWriteBoundary transactionBoundary = new SpyTransactionWriteBoundary();

  private UpdateUserUseCaseImpl updateUserUseCaseImpl;

  @BeforeEach
  void setUp() {
    updateUserUseCaseImpl =
        new UpdateUserUseCaseImpl(transactionBoundary, emailServiceImpl, userServiceImpl);
  }

  @Test
  void applyShouldReturnUpdatedUserWhenCommandIsExecuted() {
    final UpdateUserCommand command =
        UpdateUserInputTestDataBuilder.builder().build().updateUserInput();
    final User input =
        UserTestDataBuilder.builder()
            .name(command.name())
            .email(EmailVoTestDataBuilder.builder().username("updated").build().emailVo())
            .build()
            .user();
    final User user = UserTestDataBuilder.builder().build().user();
    Mockito.when(userServiceImpl.updateUser(input)).thenReturn(user);

    final User result = updateUserUseCaseImpl.execute(command);

    AssertionsForClassTypes.assertThat(result).isSameAs(user);
    Mockito.verify(emailServiceImpl).isEmailBlocked(input.email());
    Mockito.verify(userServiceImpl).updateUser(input);
    Mockito.verify(transactionBoundary).execute(Mockito.<Supplier<User>>any());
  }

  @Test
  void applyShouldRejectBlockedEmailBeforeUpdatingUser() {
    final String email = "blocked@example.com";
    final UpdateUserCommand command =
        UpdateUserInputTestDataBuilder.builder().email(email).build().updateUserInput();
    final EmailVo emailVo = EmailVoTestDataBuilder.builder().username("blocked").build().emailVo();
    Mockito.when(emailServiceImpl.isEmailBlocked(emailVo)).thenReturn(true);

    AssertionsForClassTypes.assertThatThrownBy(() -> updateUserUseCaseImpl.execute(command))
        .isInstanceOf(InvalidValueException.class)
        .hasMessage(ExceptionMessage.EMAIL_NO_ALLOWED_MESSAGE + email);

    Mockito.verifyNoInteractions(userServiceImpl);
  }
}
