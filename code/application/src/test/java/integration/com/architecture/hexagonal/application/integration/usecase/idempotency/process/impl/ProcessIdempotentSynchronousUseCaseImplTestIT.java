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
import java.util.Optional;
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

  private ProcessIdempotentSynchronousUseCaseImpl<String,String> useCase;

  @BeforeEach
  void setUp() {
    useCase =
        new ProcessIdempotentSynchronousUseCaseImpl<>(
            new IdempotencySynchronousServiceImpl(idempotencySynchronousRepositoryPort));
  }

  @Test
  void executeShouldStoreAndReturnActionResult() {
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
    final String result = "result";
    final ExecuteIdempotentSynchronousCommand<String,String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .requestSnapshot(requestSnapshot)
            .action(() -> result)
            .build()
            .executeIdempotentSynchronousCommand();
    Mockito.when(
            idempotencySynchronousRepositoryPort.claim(requestSnapshot, command.resultType()))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    Assertions.assertThat(useCase.execute(command)).isEqualTo(Optional.of(result));

    Mockito.verify(idempotencySynchronousRepositoryPort)
        .complete(requestSnapshot, result);
  }

  @Test
  void executeShouldReplayStoredResultForCompletedClaim() {
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
    final String result = "result";
    final ExecuteIdempotentSynchronousCommand<String,String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .requestSnapshot(requestSnapshot)
            .action(
                () -> {
                  throw new AssertionError();
                })
            .build()
            .executeIdempotentSynchronousCommand();
    Mockito.when(
            idempotencySynchronousRepositoryPort.claim(requestSnapshot, command.resultType()))
        .thenReturn(IdempotencyClaimStatus.COMPLETED);
    Mockito.when(
            idempotencySynchronousRepositoryPort.getCompletedResult(
                requestSnapshot, String.class))
        .thenReturn(Optional.of(result));

    Assertions.assertThat(
            useCase.execute(command))
        .isEqualTo(Optional.of(result));
  }

  @Test
  void executeShouldRejectRequestAlreadyProcessing() {
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
    final String result = "result";
    final ExecuteIdempotentSynchronousCommand<String,String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .requestSnapshot(requestSnapshot)
            .action(() -> result)
            .build()
            .executeIdempotentSynchronousCommand();
    Mockito.when(
            idempotencySynchronousRepositoryPort.claim(requestSnapshot, command.resultType()))
        .thenReturn(IdempotencyClaimStatus.PROCESSING);

    Assertions.assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IdempotencyInProgressException.class)
        .hasMessageContaining(
            ExceptionMessage.SYNCHRONOUS_OPERATION_ALREADY_BEING_PROCESSED_MESSAGE
                + requestSnapshot.idempotencyId());
  }

  @Test
  void executeShouldRethrowActionFailureAndSuppressReleaseFailure() {
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
    final IllegalArgumentException actionFailure =
        new IllegalArgumentException();
    final IllegalStateException releaseFailure = new IllegalStateException();
    final ExecuteIdempotentSynchronousCommand<String,String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .requestSnapshot(requestSnapshot)
            .action(
                () -> {
                  throw actionFailure;
                })
            .build()
            .executeIdempotentSynchronousCommand();
    Mockito.when(
            idempotencySynchronousRepositoryPort.claim(requestSnapshot, command.resultType()))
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
