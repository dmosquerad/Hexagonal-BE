package com.architecture.hexagonal.application.usecase.user.command.patch.impl;

import com.architecture.hexagonal.application.databuilder.model.command.user.PatchUserInputTestDataBuilder;
import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionWriteBoundary;
import com.architecture.hexagonal.application.model.command.user.PatchUserCommand;
import com.architecture.hexagonal.application.model.vo.patch.PatchField;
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
class PatchUserUseCaseImplTest {

  @Mock private UserServiceImpl userServiceImpl;

  @Mock private EmailServiceImpl emailServiceImpl;

  @Spy private TransactionWriteBoundary transactionBoundary = new SpyTransactionWriteBoundary();

  private PatchUserUseCaseImpl patchUserUseCaseImpl;

  @BeforeEach
  void setUp() {
    patchUserUseCaseImpl =
        new PatchUserUseCaseImpl(transactionBoundary, emailServiceImpl, userServiceImpl);
  }

  @Test
  void applyShouldReturnPatchedUserWhenCommandIsExecuted() {
    final PatchUserCommand command =
        PatchUserInputTestDataBuilder.builder().build().patchUserInput();
    final User input =
        UserTestDataBuilder.builder()
            .name(command.name())
            .email(EmailVoTestDataBuilder.builder().username("patched").build().emailVo())
            .build()
            .user();
    final User currentUser =
        UserTestDataBuilder.builder()
            .userId(command.userId())
            .name("Existing name")
            .description("Existing description")
            .build()
            .user();
    final User resolvedUser =
        UserTestDataBuilder.builder()
            .userId(currentUser.userId())
            .name(command.name())
            .description(command.description().value())
            .email(input.email())
            .build()
            .user();
    final User user = UserTestDataBuilder.builder().build().user();
    Mockito.when(userServiceImpl.findUserById(command.userId())).thenReturn(currentUser);
    Mockito.when(userServiceImpl.patchUser(resolvedUser)).thenReturn(user);

    final User result = patchUserUseCaseImpl.execute(command);

    AssertionsForClassTypes.assertThat(result).isSameAs(user);
    Mockito.verify(emailServiceImpl).isEmailBlocked(input.email());
    Mockito.verify(userServiceImpl).findUserById(command.userId());
    Mockito.verify(userServiceImpl).patchUser(resolvedUser);
    Mockito.verify(transactionBoundary).execute(Mockito.<Supplier<User>>any());
  }

  @Test
  void applyShouldRejectBlockedEmailBeforePatchingUser() {
    final String email = "blocked@example.com";
    final PatchUserCommand command =
        PatchUserInputTestDataBuilder.builder().email(email).build().patchUserInput();
    final EmailVo emailVo = EmailVoTestDataBuilder.builder().username("blocked").build().emailVo();
    Mockito.when(emailServiceImpl.isEmailBlocked(emailVo)).thenReturn(true);

    AssertionsForClassTypes.assertThatThrownBy(() -> patchUserUseCaseImpl.execute(command))
        .isInstanceOf(InvalidValueException.class)
        .hasMessage(ExceptionMessage.EMAIL_NO_ALLOWED_MESSAGE + email);

    Mockito.verifyNoInteractions(userServiceImpl);
  }

  @Test
  void applyShouldPreserveCurrentValuesWhenCommandOmitsThem() {
    final PatchUserCommand command =
        PatchUserInputTestDataBuilder.builder()
            .name("  ")
            .email("  ")
            .description(PatchField.omitted())
            .build()
            .patchUserInput();
    final User currentUser =
        UserTestDataBuilder.builder()
            .userId(command.userId())
            .name("Existing name")
            .description("Existing description")
            .build()
            .user();
    Mockito.when(userServiceImpl.findUserById(command.userId())).thenReturn(currentUser);
    Mockito.when(userServiceImpl.patchUser(currentUser)).thenReturn(currentUser);

    final User result = patchUserUseCaseImpl.execute(command);

    AssertionsForClassTypes.assertThat(result).isSameAs(currentUser);
    Mockito.verify(userServiceImpl).patchUser(currentUser);
    Mockito.verifyNoInteractions(emailServiceImpl);
  }

  @Test
  void applyShouldClearDescriptionWhenCommandExplicitlySetsItToNull() {
    final PatchUserCommand command =
        PatchUserInputTestDataBuilder.builder()
            .name(null)
            .email(null)
            .description(PatchField.present(null))
            .build()
            .patchUserInput();
    final User currentUser =
        UserTestDataBuilder.builder()
            .userId(command.userId())
            .name("Existing name")
            .description("Existing description")
            .build()
            .user();
    final User resolvedUser =
        UserTestDataBuilder.builder()
            .userId(currentUser.userId())
            .name(currentUser.name())
            .description(null)
            .email(currentUser.email())
            .build()
            .user();
    Mockito.when(userServiceImpl.findUserById(command.userId())).thenReturn(currentUser);
    Mockito.when(userServiceImpl.patchUser(resolvedUser)).thenReturn(resolvedUser);

    final User result = patchUserUseCaseImpl.execute(command);

    AssertionsForClassTypes.assertThat(result.description()).isNull();
    Mockito.verify(userServiceImpl).patchUser(resolvedUser);
    Mockito.verifyNoInteractions(emailServiceImpl);
  }
}
