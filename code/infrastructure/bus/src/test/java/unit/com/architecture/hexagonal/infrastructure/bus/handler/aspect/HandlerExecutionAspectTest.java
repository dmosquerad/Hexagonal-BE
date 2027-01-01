package com.architecture.hexagonal.infrastructure.bus.handler.aspect;

import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.domain.model.vo.email.factory.EmailVoFactory;
import com.architecture.hexagonal.infrastructure.bus.handler.decorator.HandlerExecutionDecorator;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.util.Set;
import org.aspectj.lang.ProceedingJoinPoint;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class HandlerExecutionAspectTest {

  private final Validator validator = Mockito.mock(Validator.class);
  private final HandlerExecutionAspect aspect =
      new HandlerExecutionAspect(new HandlerExecutionDecorator(validator));

  @Test
  void validatesCommandInputBeforeCallingUseCase() throws Throwable {
    final CreateUserCommand command =
        CreateUserCommand.builder()
            .email(EmailVoFactory.from("test@example.com"))
            .name("Test")
            .build();
    final ProceedingJoinPoint joinPoint = Mockito.mock(ProceedingJoinPoint.class);
    Mockito.when(joinPoint.getArgs()).thenReturn(new Object[] {command});
    Mockito.when(joinPoint.getTarget()).thenReturn(new Object());
    Mockito.when(joinPoint.proceed()).thenReturn("Test");
    Mockito.when(validator.validate(command)).thenReturn(Set.of());

    Assertions.assertThat(aspect.execute(joinPoint)).isEqualTo("Test");
    Mockito.verify(validator).validate(command);
    Mockito.verify(joinPoint).proceed();
  }

  @Test
  void rejectsValidationViolationsWithoutCallingUseCase() throws Throwable {
    final CreateUserCommand command =
        CreateUserCommand.builder()
            .email(EmailVoFactory.from("test@example.com"))
            .name("Test")
            .build();
    final ProceedingJoinPoint joinPoint = Mockito.mock(ProceedingJoinPoint.class);
    Mockito.when(joinPoint.getArgs()).thenReturn(new Object[] {command});
    Mockito.when(joinPoint.getTarget()).thenReturn(new Object());
    @SuppressWarnings("unchecked")
    final ConstraintViolation<CreateUserCommand> violation =
        Mockito.mock(ConstraintViolation.class);
    Mockito.when(validator.validate(command)).thenReturn(Set.of(violation));

    Assertions.assertThatThrownBy(() -> aspect.execute(joinPoint))
        .isInstanceOf(ConstraintViolationException.class);
    Mockito.verify(joinPoint, Mockito.never()).proceed();
  }

  @Test
  void invokesWithoutInputAndPropagatesFailures() throws Throwable {
    final ProceedingJoinPoint joinPoint = Mockito.mock(ProceedingJoinPoint.class);
    Mockito.when(joinPoint.getArgs()).thenReturn(new Object[0]);
    Mockito.when(joinPoint.getTarget()).thenReturn(new Object());
    Mockito.when(joinPoint.proceed()).thenReturn("result");

    Assertions.assertThat(aspect.execute(joinPoint)).isEqualTo("result");
    Mockito.verifyNoInteractions(validator);

    final IllegalStateException failure = new IllegalStateException();
    Mockito.doThrow(failure).when(joinPoint).proceed();
    Assertions.assertThatThrownBy(() -> aspect.execute(joinPoint)).isSameAs(failure);
  }
}
