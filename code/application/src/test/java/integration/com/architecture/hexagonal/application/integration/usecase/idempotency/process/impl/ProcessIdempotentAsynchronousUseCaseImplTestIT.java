package com.architecture.hexagonal.application.integration.usecase.idempotency.process.impl;

import com.architecture.hexagonal.application.databuilder.model.command.idempotency.ExecuteIdempotentAsynchronousCommandTestDataBuilder;
import com.architecture.hexagonal.application.exception.IdempotencyInProgressException;
import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentAsynchronousCommand;
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencyAsynchronousServiceImpl;
import com.architecture.hexagonal.application.usecase.idempotency.process.impl.ProcessIdempotentAsynchronousUseCaseImpl;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencyAsynchronousRepositoryPort;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProcessIdempotentAsynchronousUseCaseImplTestIT {

  @Mock private IdempotencyAsynchronousRepositoryPort idempotencyAsynchronousRepositoryPort;
  @Mock private Runnable action;

  private ProcessIdempotentAsynchronousUseCaseImpl useCase;

  @BeforeEach
  void setUp() {
    useCase =
        new ProcessIdempotentAsynchronousUseCaseImpl(
            new IdempotencyAsynchronousServiceImpl(idempotencyAsynchronousRepositoryPort));
  }

  @Test
  void executeShouldCompleteClaimAfterActionSucceeds() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000001");
    final ExecuteIdempotentAsynchronousCommand command =
        ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
            .idempotencyId(idempotencyId)
            .action(action)
            .build()
            .executeIdempotentAsynchronousCommand();
    Mockito.when(idempotencyAsynchronousRepositoryPort.claim(idempotencyId))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    useCase.execute(command);

    Mockito.verify(action).run();
    Mockito.verify(idempotencyAsynchronousRepositoryPort).complete(idempotencyId);
  }

  @Test
  void executeShouldSkipCompletedOperation() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000002");
    final ExecuteIdempotentAsynchronousCommand command =
        ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
            .idempotencyId(idempotencyId)
            .action(action)
            .build()
            .executeIdempotentAsynchronousCommand();
    Mockito.when(idempotencyAsynchronousRepositoryPort.claim(idempotencyId))
        .thenReturn(IdempotencyClaimStatus.COMPLETED);

    useCase.execute(command);

    Mockito.verifyNoInteractions(action);
    Mockito.verify(idempotencyAsynchronousRepositoryPort).claim(idempotencyId);
  }

  @Test
  void executeShouldRejectOperationAlreadyProcessing() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000003");
    final ExecuteIdempotentAsynchronousCommand command =
        ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
            .idempotencyId(idempotencyId)
            .action(action)
            .build()
            .executeIdempotentAsynchronousCommand();
    Mockito.when(idempotencyAsynchronousRepositoryPort.claim(idempotencyId))
        .thenReturn(IdempotencyClaimStatus.PROCESSING);

    Assertions.assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IdempotencyInProgressException.class)
        .hasMessageContaining(
            ExceptionMessage.ASYNCHRONOUS_OPERATION_ALREADY_BEING_PROCESSED_MESSAGE
                + idempotencyId);

    Mockito.verifyNoInteractions(action);
  }

  @Test
  void executeShouldRethrowActionFailureAndSuppressReleaseFailure() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000005");
    final IllegalArgumentException actionFailure =
        new IllegalArgumentException();
    final IllegalStateException releaseFailure = new IllegalStateException();
    final Runnable failingAction =
        () -> {
          throw actionFailure;
        };
    final ExecuteIdempotentAsynchronousCommand command =
        ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
            .idempotencyId(idempotencyId)
            .action(failingAction)
            .build()
            .executeIdempotentAsynchronousCommand();
    Mockito.when(idempotencyAsynchronousRepositoryPort.claim(idempotencyId))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);
    Mockito.doThrow(releaseFailure)
        .when(idempotencyAsynchronousRepositoryPort)
        .release(idempotencyId);

    Assertions.assertThatThrownBy(() -> useCase.execute(command))
        .isSameAs(actionFailure)
        .satisfies(
            failure ->
                Assertions.assertThat(failure.getSuppressed())
                    .containsExactly(releaseFailure));

    Mockito.verify(idempotencyAsynchronousRepositoryPort).release(idempotencyId);
  }
}
