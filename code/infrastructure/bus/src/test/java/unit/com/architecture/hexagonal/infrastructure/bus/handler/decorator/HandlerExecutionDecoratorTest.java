package com.architecture.hexagonal.infrastructure.bus.handler.decorator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.architecture.hexagonal.infrastructure.bus.databuilder.handler.context.HandlerExecutionContextTestDataBuilder;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class HandlerExecutionDecoratorTest {

  @Mock private Validator validator;
  private HandlerExecutionDecorator handlerExecutionDecorator;

  @BeforeEach
  void setUp() {
    handlerExecutionDecorator = new HandlerExecutionDecorator(validator);
  }

  @Test
  void decorateShouldValidateMessageBeforeExecutingUseCase() {
    final Object message = new Object();
    Mockito.when(validator.validate(message)).thenReturn(Set.of());

    final String result =
        handlerExecutionDecorator.decorate(
            HandlerExecutionContextTestDataBuilder.<String>builder()
                .handlerName(TestUseCase.class.getSimpleName())
                .message(Optional.of(message))
                .execution(() -> "completed")
                .build()
                .handlerExecutionContext());

    assertThat(result).isEqualTo("completed");
    Mockito.verify(validator).validate(message);
  }

  @Test
  void decorateShouldNotExecuteUseCaseWhenMessageIsInvalid() {
    final Object message = new Object();
    @SuppressWarnings("unchecked")
    final ConstraintViolation<Object> violation = Mockito.mock(ConstraintViolation.class);
    final AtomicBoolean executed = new AtomicBoolean();
    Mockito.when(validator.validate(message)).thenReturn(Set.of(violation));

    assertThatThrownBy(
            () ->
                handlerExecutionDecorator.decorate(
                    HandlerExecutionContextTestDataBuilder.<String>builder()
                        .handlerName(TestUseCase.class.getSimpleName())
                        .message(Optional.of(message))
                        .execution(
                            () -> {
                              executed.set(true);
                              return "must not run";
                            })
                        .build()
                        .handlerExecutionContext()))
        .isInstanceOf(ConstraintViolationException.class);
    assertThat(executed).isFalse();
  }

  private interface TestUseCase {}
}
