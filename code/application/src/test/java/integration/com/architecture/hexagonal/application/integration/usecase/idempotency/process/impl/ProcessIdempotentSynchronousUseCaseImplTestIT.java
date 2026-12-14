package com.architecture.hexagonal.application.integration.usecase.idempotency.process.impl;

import com.architecture.hexagonal.application.exception.IdempotencyInProgressException;
import com.architecture.hexagonal.application.databuilder.model.command.idempotency.ExecuteIdempotentSynchronousCommandTestDataBuilder;
import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentSynchronousCommand;
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencySynchronousServiceImpl;
import com.architecture.hexagonal.application.usecase.idempotency.process.impl.ProcessIdempotentSynchronousUseCaseImpl;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyRequestTestDataBuilder;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencySynchronousRepositoryPort;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProcessIdempotentSynchronousUseCaseImplTestIT {

  @Mock private IdempotencySynchronousRepositoryPort idempotencySynchronousRepositoryPort;

  private ProcessIdempotentSynchronousUseCaseImpl<String> useCase;

  @BeforeEach
  void setUp() {
    useCase =
        new ProcessIdempotentSynchronousUseCaseImpl<>(
            new IdempotencySynchronousServiceImpl(idempotencySynchronousRepositoryPort));
  }

  @Test
  void executeShouldStoreAndReturnActionResult() {
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder()
            .build()
            .idempotencyRequest();
    final String result = "result";
    final ExecuteIdempotentSynchronousCommand<String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .requestSnapshot(requestSnapshot)
            .action(() -> result)
            .build()
            .executeIdempotentSynchronousCommand();
    Mockito.when(
            idempotencySynchronousRepositoryPort.claim(requestSnapshot))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    Assertions.assertThat(useCase.execute(command)).isEqualTo(result);

    Mockito.verify(idempotencySynchronousRepositoryPort)
        .saveRequestSnapshot(Mockito.eq(requestSnapshot));
    Mockito.verify(idempotencySynchronousRepositoryPort)
        .complete(requestSnapshot, result);
  }

  @Test
  void executeShouldReplayStoredResultForCompletedClaim() {
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder()
            .build()
            .idempotencyRequest();
    final String result = "result";
    final ExecuteIdempotentSynchronousCommand<String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .requestSnapshot(requestSnapshot)
            .action(
                () -> {
                  throw new AssertionError("Action should not run for a completed claim");
                })
            .build()
            .executeIdempotentSynchronousCommand();
    Mockito.when(
            idempotencySynchronousRepositoryPort.claim(requestSnapshot))
        .thenReturn(IdempotencyClaimStatus.COMPLETED);
    Mockito.when(
            idempotencySynchronousRepositoryPort.getCompletedResult(
                requestSnapshot, String.class))
        .thenReturn(result);

    Assertions.assertThat(
            useCase.execute(command))
        .isEqualTo(result);
  }

  @Test
  void executeShouldRejectRequestAlreadyProcessing() {
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder()
            .build()
            .idempotencyRequest();
    final String result = "result";
    final ExecuteIdempotentSynchronousCommand<String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .requestSnapshot(requestSnapshot)
            .action(() -> result)
            .build()
            .executeIdempotentSynchronousCommand();
    Mockito.when(
            idempotencySynchronousRepositoryPort.claim(requestSnapshot))
        .thenReturn(IdempotencyClaimStatus.PROCESSING);

    Assertions.assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IdempotencyInProgressException.class)
        .hasMessageContaining(
            ExceptionMessage.SYNCHRONOUS_OPERATION_ALREADY_BEING_PROCESSED_MESSAGE
                + requestSnapshot.idempotencyId());
  }

  @Test
  void executeShouldRejectUnsupportedClaimStatus() {
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder()
            .build()
            .idempotencyRequest();
    final String result = "result";
    final ExecuteIdempotentSynchronousCommand<String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .requestSnapshot(requestSnapshot)
            .action(() -> result)
            .build()
            .executeIdempotentSynchronousCommand();
    Mockito.when(
            idempotencySynchronousRepositoryPort.claim(requestSnapshot))
        .thenReturn(null);

    Assertions.assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(ExceptionMessage.UNSUPPORTED_IDEMPOTENCY_CLAIM_STATUS_MESSAGE);
  }

  @Test
  void executeShouldRethrowActionFailureAndSuppressReleaseFailure() {
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder()
            .build()
            .idempotencyRequest();
    final IllegalArgumentException actionFailure =
        new IllegalArgumentException("action failed");
    final IllegalStateException releaseFailure = new IllegalStateException("release failed");
    final ExecuteIdempotentSynchronousCommand<String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .requestSnapshot(requestSnapshot)
            .action(
                () -> {
                  throw actionFailure;
                })
            .build()
            .executeIdempotentSynchronousCommand();
    Mockito.when(
            idempotencySynchronousRepositoryPort.claim(requestSnapshot))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);
    Mockito.doThrow(releaseFailure)
        .when(idempotencySynchronousRepositoryPort)
        .release(requestSnapshot);

    Assertions.assertThatThrownBy(
            () -> useCase.execute(command))
        .isSameAs(actionFailure)
        .satisfies(
            failure ->
                Assertions.assertThat(failure.getSuppressed())
                    .containsExactly(releaseFailure));

    Mockito.verify(idempotencySynchronousRepositoryPort)
        .release(requestSnapshot);
  }

}
