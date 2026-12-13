package com.architecture.hexagonal.application.usecase.idempotency.process.impl;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.architecture.hexagonal.application.databuilder.model.command.idempotency.ExecuteIdempotentAsynchronousCommandTestDataBuilder;
import com.architecture.hexagonal.application.exception.IdempotencyInProgressException;
import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentAsynchronousCommand;
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencyAsynchronousServiceImpl;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.model.vo.exception.FailureType;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProcessIdempotentAsynchronousUseCaseImplTest {

  @Mock IdempotencyAsynchronousServiceImpl idempotencyAsynchronousServiceImpl;

  ProcessIdempotentAsynchronousUseCaseImpl useCase;

  @BeforeEach
  void setUp() {
    useCase = new ProcessIdempotentAsynchronousUseCaseImpl(idempotencyAsynchronousServiceImpl);
  }

  @Test
  void executeShouldCompleteClaimAfterActionSucceeds() {
    final Runnable action = Mockito.mock(Runnable.class);
    final ExecuteIdempotentAsynchronousCommand command =
        ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
            .action(action)
            .build()
            .executeIdempotentAsynchronousCommand();
    when(idempotencyAsynchronousServiceImpl.claim(command.idempotencyId()))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    useCase.execute(command);

    verify(action).run();
    verify(idempotencyAsynchronousServiceImpl).complete(command.idempotencyId());
  }

  @Test
  void executeShouldSkipCompletedAsynchronousOperation() {
    final Runnable action = Mockito.mock(Runnable.class);
    final ExecuteIdempotentAsynchronousCommand command =
        ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
            .action(action)
            .build()
            .executeIdempotentAsynchronousCommand();
    when(idempotencyAsynchronousServiceImpl.claim(command.idempotencyId()))
        .thenReturn(IdempotencyClaimStatus.COMPLETED);

    useCase.execute(command);

    Mockito.verifyNoInteractions(action);
  }

  @Test
  void executeShouldRejectAsynchronousOperationAlreadyProcessing() {
    final Runnable action = Mockito.mock(Runnable.class);
    final ExecuteIdempotentAsynchronousCommand command =
        ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
            .action(action)
            .build()
            .executeIdempotentAsynchronousCommand();
    when(idempotencyAsynchronousServiceImpl.claim(command.idempotencyId()))
        .thenReturn(IdempotencyClaimStatus.PROCESSING);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IdempotencyInProgressException.class)
        .hasFieldOrPropertyWithValue("failureType", FailureType.RETRYABLE)
        .hasMessageContaining(
            ExceptionMessage.ASYNCHRONOUS_OPERATION_ALREADY_BEING_PROCESSED_MESSAGE
                + command.idempotencyId());

    Mockito.verifyNoInteractions(action);
  }

  @Test
  void executeShouldRejectUnsupportedClaimStatus() {
    final Runnable action = Mockito.mock(Runnable.class);
    final ExecuteIdempotentAsynchronousCommand command =
        ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
            .action(action)
            .build()
            .executeIdempotentAsynchronousCommand();
    when(idempotencyAsynchronousServiceImpl.claim(command.idempotencyId())).thenReturn(null);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(ExceptionMessage.UNSUPPORTED_IDEMPOTENCY_CLAIM_STATUS_MESSAGE);

    Mockito.verifyNoInteractions(action);
  }

  @Test
  void executeShouldReleaseClaimAndRethrowWhenActionFails() {
    final Runnable action =
        () -> {
          throw new IllegalArgumentException("action failed");
        };
    final ExecuteIdempotentAsynchronousCommand command =
        ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
            .action(action)
            .build()
            .executeIdempotentAsynchronousCommand();
    when(idempotencyAsynchronousServiceImpl.claim(command.idempotencyId()))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("action failed");

    verify(idempotencyAsynchronousServiceImpl).release(command.idempotencyId());
  }
}
