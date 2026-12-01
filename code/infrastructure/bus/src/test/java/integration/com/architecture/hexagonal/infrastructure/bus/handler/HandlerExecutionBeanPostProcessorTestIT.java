package com.architecture.hexagonal.infrastructure.bus.handler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.application.usecase.inbox.command.retry.RetryInboxUseCase;
import com.architecture.hexagonal.application.usecase.user.command.create.CreateUserUseCase;
import com.architecture.hexagonal.domain.databuilder.model.entity.user.UserTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.user.User;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(classes = HandlerExecutionBeanPostProcessorTestIT.class)
@Import({HandlerExecutionDecorator.class, HandlerExecutionBeanPostProcessor.class})
class HandlerExecutionBeanPostProcessorTestIT {

  @MockitoBean private Validator validator;
  @MockitoBean private RetryInboxUseCase retryInboxUseCase;
  @MockitoBean private CreateUserUseCase createUserUseCase;
  @MockitoBean private ConstraintViolation<CreateUserCommand> violation;
  @Autowired private HandlerExecutionBeanPostProcessor handlerExecutionBeanPostProcessor;

  @Test
  void commandShouldBeValidatedAndExceptionsShouldPropagate() {
    final CreateUserCommand command =
        CreateUserCommand.builder().email("test@example.com").name("Test User").build();
    final User user = UserTestDataBuilder.builder().build().user();
    final RuntimeException failure = new IllegalStateException("application failure");
    Mockito.when(validator.validate(command)).thenReturn(Set.of());
    Mockito.when(createUserUseCase.handle(command)).thenReturn(user).thenThrow(failure);

    final CreateUserUseCase decoratedUseCase =
        (CreateUserUseCase)
            handlerExecutionBeanPostProcessor.postProcessAfterInitialization(
                createUserUseCase, "createUserUseCase");

    assertThat(decoratedUseCase.handle(command)).isSameAs(user);
    assertThatThrownBy(() -> decoratedUseCase.handle(command)).isSameAs(failure);

    Mockito.verify(validator, Mockito.times(2)).validate(command);
    Mockito.verify(createUserUseCase, Mockito.times(2)).handle(command);
  }

  @Test
  void noArgumentUseCaseShouldBeDecoratedWithoutValidation() {
    final Object decoratedUseCase =
        handlerExecutionBeanPostProcessor.postProcessAfterInitialization(
            retryInboxUseCase, "retryInboxUseCase");

    assertThat(decoratedUseCase).isInstanceOf(RetryInboxUseCase.class);
    ((RetryInboxUseCase) decoratedUseCase).handle();

    Mockito.verifyNoInteractions(validator);
    Mockito.verify(retryInboxUseCase).handle();
  }

  @Test
  void annotatedUseCaseShouldNotRunWhenHandleInputIsInvalid() {
    final CreateUserCommand command =
        CreateUserCommand.builder().email("test@example.com").name("Test User").build();
    Mockito.when(validator.validate(command)).thenReturn(Set.of(violation));

    final CreateUserUseCase decoratedUseCase =
        (CreateUserUseCase)
            handlerExecutionBeanPostProcessor.postProcessAfterInitialization(
                createUserUseCase, "createUserUseCase");

    assertThatThrownBy(() -> decoratedUseCase.handle(command))
        .isInstanceOf(ConstraintViolationException.class);
    Mockito.verifyNoInteractions(createUserUseCase);
  }
}
