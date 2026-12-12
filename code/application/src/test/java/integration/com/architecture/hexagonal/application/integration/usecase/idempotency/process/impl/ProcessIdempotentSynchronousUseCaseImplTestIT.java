package com.architecture.hexagonal.application.integration.usecase.idempotency.process.impl;

import com.architecture.hexagonal.application.exception.IdempotencyInProgressException;
import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentSynchronousCommand;
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencyServiceImpl;
import com.architecture.hexagonal.application.usecase.idempotency.process.impl.ProcessIdempotentSynchronousUseCaseImpl;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencyRepositoryWritePort;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProcessIdempotentSynchronousUseCaseImplTestIT {

  private static final String RESULT = "result";
  private static final UUID IDEMPOTENCY_ID =
      UUID.fromString("00000000-0000-0000-0000-000000000001");

  @Mock private IdempotencyRepositoryWritePort idempotencyRepositoryWritePort;

  private ProcessIdempotentSynchronousUseCaseImpl useCase;

  @BeforeEach
  void setUp() {
    useCase =
        new ProcessIdempotentSynchronousUseCaseImpl(
            new IdempotencyServiceImpl(idempotencyRepositoryWritePort));
  }

  @Test
  void executeShouldStoreAndReturnActionResult() {
    Mockito.when(idempotencyRepositoryWritePort.claim(IDEMPOTENCY_ID))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    Assertions.assertThat(useCase.execute(command(() -> RESULT))).isEqualTo(RESULT);

    Mockito.verify(idempotencyRepositoryWritePort).complete(IDEMPOTENCY_ID, RESULT);
  }

  @Test
  void executeShouldReplayStoredResultForCompletedClaim() {
    Mockito.when(idempotencyRepositoryWritePort.claim(IDEMPOTENCY_ID))
        .thenReturn(IdempotencyClaimStatus.COMPLETED);
    Mockito.when(idempotencyRepositoryWritePort.getCompletedResult(IDEMPOTENCY_ID, String.class))
        .thenReturn(RESULT);

    Assertions.assertThat(
            useCase.execute(
                command(
                    () -> {
                      throw new AssertionError("Action should not run for a completed claim");
                    })))
        .isEqualTo(RESULT);
  }

  @Test
  void executeShouldRejectRequestAlreadyProcessing() {
    Mockito.when(idempotencyRepositoryWritePort.claim(IDEMPOTENCY_ID))
        .thenReturn(IdempotencyClaimStatus.PROCESSING);

    Assertions.assertThatThrownBy(() -> useCase.execute(command(() -> RESULT)))
        .isInstanceOf(IdempotencyInProgressException.class)
        .hasMessageContaining(
            ExceptionMessage.SYNCHRONOUS_OPERATION_ALREADY_BEING_PROCESSED_MESSAGE
                + IDEMPOTENCY_ID);
  }

  @Test
  void executeShouldRejectUnsupportedClaimStatus() {
    Mockito.when(idempotencyRepositoryWritePort.claim(IDEMPOTENCY_ID)).thenReturn(null);

    Assertions.assertThatThrownBy(() -> useCase.execute(command(() -> RESULT)))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(ExceptionMessage.UNSUPPORTED_IDEMPOTENCY_CLAIM_STATUS_MESSAGE);
  }

  @Test
  void executeShouldRethrowActionFailureAndSuppressReleaseFailure() {
    final IllegalArgumentException actionFailure =
        new IllegalArgumentException("action failed");
    final IllegalStateException releaseFailure = new IllegalStateException("release failed");
    Mockito.when(idempotencyRepositoryWritePort.claim(IDEMPOTENCY_ID))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);
    Mockito.doThrow(releaseFailure).when(idempotencyRepositoryWritePort).release(IDEMPOTENCY_ID);

    Assertions.assertThatThrownBy(
            () ->
                useCase.execute(
                    command(
                        () -> {
                          throw actionFailure;
                        })))
        .isSameAs(actionFailure)
        .satisfies(
            failure ->
                Assertions.assertThat(failure.getSuppressed())
                    .containsExactly(releaseFailure));

    Mockito.verify(idempotencyRepositoryWritePort).release(IDEMPOTENCY_ID);
  }

  private ExecuteIdempotentSynchronousCommand<String> command(
      final java.util.function.Supplier<String> commandAction) {
    return ExecuteIdempotentSynchronousCommand.<String>builder()
        .idempotencyId(IDEMPOTENCY_ID)
        .action(commandAction)
        .resultType(String.class)
        .build();
  }
}
