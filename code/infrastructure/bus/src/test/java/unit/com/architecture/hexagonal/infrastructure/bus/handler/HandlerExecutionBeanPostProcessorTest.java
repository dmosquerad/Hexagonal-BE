package com.architecture.hexagonal.infrastructure.bus.handler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.application.usecase.inbox.command.retry.RetryInboxUseCase;
import com.architecture.hexagonal.application.usecase.user.command.create.CreateUserUseCase;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.model.vo.email.factory.EmailVoFactory;
import jakarta.validation.Validator;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class HandlerExecutionBeanPostProcessorTest {

  @Mock Validator validator;

  HandlerExecutionDecorator handlerExecutionDecorator;

  HandlerExecutionBeanPostProcessor handlerExecutionBeanPostProcessor;

  @BeforeEach
  void setUp() {
    handlerExecutionDecorator = Mockito.spy(new HandlerExecutionDecorator(validator));
    handlerExecutionBeanPostProcessor =
        new HandlerExecutionBeanPostProcessor(handlerExecutionDecorator);
  }

  @Test
  void postProcessAfterInitializationShouldReturnBeanWhenItIsNotAHandler() {
    final Object bean = new Object();

    final Object result =
        handlerExecutionBeanPostProcessor.postProcessAfterInitialization(bean, "bean");

    assertThat(result).isSameAs(bean);
    Mockito.verifyNoInteractions(handlerExecutionDecorator);
  }

  @Test
  void postProcessAfterInitializationShouldDecorateInputHandlerAndDelegateOtherMethods() {
    final CreateUserUseCase handler = Mockito.mock(CreateUserUseCase.class);
    final CreateUserCommand command =
        CreateUserCommand.builder().email("test@example.com").name("Test User").build();
    final User user =
        User.builder()
            .userId(UUID.fromString("4059510b-ceb3-4d4c-913e-1759acbd62a4"))
            .name("Test User")
            .email(EmailVoFactory.from("test@example.com"))
            .build();

    Mockito.when(handler.handle(command)).thenReturn(user);
    Mockito.when(validator.validate(command)).thenReturn(Set.of());

    final CreateUserUseCase decorated =
        (CreateUserUseCase)
            handlerExecutionBeanPostProcessor.postProcessAfterInitialization(handler, "handler");

    assertThat(decorated.handle(command)).isSameAs(user);
    assertThat(decorated.toString()).isEqualTo(handler.toString());
    Mockito.verify(handler).handle(command);
    Mockito.verify(handlerExecutionDecorator)
        .decorate(
            Mockito.argThat(
                (HandlerExecutionContext<?> context) ->
                    context.handlerType().equals(handler.getClass())
                        && context.message().equals(Optional.of(command))));
    Mockito.verify(validator).validate(command);
  }

  @Test
  void postProcessAfterInitializationShouldDecorateHandlerWithoutInput() {
    final RetryInboxUseCase handler = Mockito.mock(RetryInboxUseCase.class);

    final RetryInboxUseCase decorated =
        (RetryInboxUseCase)
            handlerExecutionBeanPostProcessor.postProcessAfterInitialization(handler, "handler");

    assertThat(decorated.handle()).isNull();
    Mockito.verify(handler).handle();
    Mockito.verify(handlerExecutionDecorator)
        .decorate(
            Mockito.argThat(
                (HandlerExecutionContext<?> context) ->
                    context.handlerType().equals(handler.getClass())
                        && context.message().isEmpty()));
    Mockito.verifyNoInteractions(validator);
  }

  @Test
  void postProcessAfterInitializationShouldPropagateRuntimeExceptionFromHandler() {
    final RuntimeException failure = new IllegalStateException("handler failed");
    final CreateUserUseCase handler = Mockito.mock(CreateUserUseCase.class);
    final CreateUserCommand command =
        CreateUserCommand.builder().email("test@example.com").name("Test User").build();
    Mockito.when(validator.validate(command)).thenReturn(Set.of());
    Mockito.when(handler.handle(command)).thenThrow(failure);

    final CreateUserUseCase decorated =
        (CreateUserUseCase)
            handlerExecutionBeanPostProcessor.postProcessAfterInitialization(handler, "handler");

    assertThatThrownBy(() -> decorated.handle(command)).isSameAs(failure);
  }
}
