package com.architecture.hexagonal.application.integration.usecase.idempotency.process.impl;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.architecture.hexagonal.application.exception.IdempotencyInProgressException;
import com.architecture.hexagonal.application.databuilder.model.command.idempotency.ExecuteIdempotentAsynchronousCommandTestDataBuilder;
import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentAsynchronousCommand;
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencyAsynchronousServiceImpl;
import com.architecture.hexagonal.application.usecase.idempotency.process.impl.ProcessIdempotentAsynchronousUseCaseImpl;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencyAsynchronousRepositoryPort;
import java.util.UUID;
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
    when(idempotencyAsynchronousRepositoryPort.claim(idempotencyId))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    useCase.execute(command);

    verify(action).run();
    verify(idempotencyAsynchronousRepositoryPort).complete(idempotencyId);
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
    when(idempotencyAsynchronousRepositoryPort.claim(idempotencyId))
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
    when(idempotencyAsynchronousRepositoryPort.claim(idempotencyId))
        .thenReturn(IdempotencyClaimStatus.PROCESSING);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IdempotencyInProgressException.class)
        .hasMessageContaining(
            ExceptionMessage.ASYNCHRONOUS_OPERATION_ALREADY_BEING_PROCESSED_MESSAGE
                + idempotencyId);

    Mockito.verifyNoInteractions(action);
  }

  @Test
  void executeShouldRejectUnsupportedClaimStatus() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000004");
    final ExecuteIdempotentAsynchronousCommand command =
        ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
            .idempotencyId(idempotencyId)
            .action(action)
            .build()
            .executeIdempotentAsynchronousCommand();
    when(idempotencyAsynchronousRepositoryPort.claim(idempotencyId)).thenReturn(null);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(ExceptionMessage.UNSUPPORTED_IDEMPOTENCY_CLAIM_STATUS_MESSAGE);

    Mockito.verifyNoInteractions(action);
  }

  @Test
  void executeShouldRethrowActionFailureAndSuppressReleaseFailure() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000005");
    final IllegalArgumentException actionFailure =
        new IllegalArgumentException("action failed");
    final IllegalStateException releaseFailure = new IllegalStateException("release failed");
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
    when(idempotencyAsynchronousRepositoryPort.claim(idempotencyId))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);
    doThrow(releaseFailure)
        .when(idempotencyAsynchronousRepositoryPort)
        .release(idempotencyId);

    assertThatThrownBy(() -> useCase.execute(command))
        .isSameAs(actionFailure)
        .satisfies(
            failure ->
                org.assertj.core.api.Assertions.assertThat(failure.getSuppressed())
                    .containsExactly(releaseFailure));

    verify(idempotencyAsynchronousRepositoryPort).release(idempotencyId);
  }
}
