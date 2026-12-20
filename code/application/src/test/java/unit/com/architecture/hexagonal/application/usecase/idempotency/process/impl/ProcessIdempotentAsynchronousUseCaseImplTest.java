package com.architecture.hexagonal.application.usecase.idempotency.process.impl;

import com.architecture.hexagonal.application.databuilder.model.command.idempotency.ExecuteIdempotentAsynchronousCommandTestDataBuilder;
import com.architecture.hexagonal.application.exception.IdempotencyInProgressException;
import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentAsynchronousCommand;
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencyAsynchronousServiceImpl;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.model.vo.exception.FailureType;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProcessIdempotentAsynchronousUseCaseImplTest {

  @Mock IdempotencyAsynchronousServiceImpl idempotencyAsynchronousServiceImpl;
  @Mock Runnable action;

  ProcessIdempotentAsynchronousUseCaseImpl useCase;

  @BeforeEach
  void setUp() {
    useCase = new ProcessIdempotentAsynchronousUseCaseImpl(idempotencyAsynchronousServiceImpl);
  }

  @Test
  void executeShouldCompleteClaimAfterActionSucceeds() {
    final ExecuteIdempotentAsynchronousCommand command =
        ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
            .action(action)
            .build()
            .executeIdempotentAsynchronousCommand();
    Mockito.when(idempotencyAsynchronousServiceImpl.claim(command.idempotencyId()))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    useCase.execute(command);

    Mockito.verify(action).run();
    Mockito.verify(idempotencyAsynchronousServiceImpl).complete(command.idempotencyId());
  }

  @Test
  void executeShouldSkipCompletedAsynchronousOperation() {
    final ExecuteIdempotentAsynchronousCommand command =
        ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
            .action(action)
            .build()
            .executeIdempotentAsynchronousCommand();
    Mockito.when(idempotencyAsynchronousServiceImpl.claim(command.idempotencyId()))
        .thenReturn(IdempotencyClaimStatus.COMPLETED);

    useCase.execute(command);

    Mockito.verifyNoInteractions(action);
  }

  @Test
  void executeShouldRetryOperationWhenClaimStatusIsError() {
    final ExecuteIdempotentAsynchronousCommand command =
        ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
            .action(action)
            .build()
            .executeIdempotentAsynchronousCommand();
    Mockito.when(idempotencyAsynchronousServiceImpl.claim(command.idempotencyId()))
        .thenReturn(IdempotencyClaimStatus.ERROR);

    useCase.execute(command);

    Mockito.verify(action).run();
    Mockito.verify(idempotencyAsynchronousServiceImpl).complete(command.idempotencyId());
  }

  @Test
  void executeShouldRejectAsynchronousOperationAlreadyProcessing() {
    final ExecuteIdempotentAsynchronousCommand command =
        ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
            .action(action)
            .build()
            .executeIdempotentAsynchronousCommand();
    Mockito.when(idempotencyAsynchronousServiceImpl.claim(command.idempotencyId()))
        .thenReturn(IdempotencyClaimStatus.PROCESSING);

    Assertions.assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IdempotencyInProgressException.class)
        .hasFieldOrPropertyWithValue("failureType", FailureType.RETRYABLE)
        .hasMessageContaining(
            ExceptionMessage.ASYNCHRONOUS_OPERATION_ALREADY_BEING_PROCESSED_MESSAGE
                + command.idempotencyId());

    Mockito.verifyNoInteractions(action);
  }

  @Test
  void executeShouldReleaseClaimAndRethrowWhenActionFails() {
    Mockito.doThrow(new IllegalArgumentException()).when(action).run();
    final ExecuteIdempotentAsynchronousCommand command =
        ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
            .action(action)
            .build()
            .executeIdempotentAsynchronousCommand();
    Mockito.when(idempotencyAsynchronousServiceImpl.claim(command.idempotencyId()))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    Assertions.assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalArgumentException.class);
    ;

    Mockito.verify(idempotencyAsynchronousServiceImpl).release(command.idempotencyId());
  }
}
