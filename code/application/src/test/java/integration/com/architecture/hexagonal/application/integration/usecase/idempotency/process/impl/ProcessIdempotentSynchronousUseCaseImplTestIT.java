package com.architecture.hexagonal.application.integration.usecase.idempotency.process.impl;

import com.architecture.hexagonal.application.exception.IdempotencyInProgressException;
import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentSynchronousCommand;
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencySynchronousServiceImpl;
import com.architecture.hexagonal.application.usecase.idempotency.process.impl.ProcessIdempotentSynchronousUseCaseImpl;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencySynchronousRepositoryPort;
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
  private static final String REQUEST_FINGERPRINT = "request-fingerprint";

  @Mock private IdempotencySynchronousRepositoryPort idempotencySynchronousRepositoryPort;

  private ProcessIdempotentSynchronousUseCaseImpl useCase;

  @BeforeEach
  void setUp() {
    useCase =
        new ProcessIdempotentSynchronousUseCaseImpl(
            new IdempotencySynchronousServiceImpl(idempotencySynchronousRepositoryPort));
  }

  @Test
  void executeShouldStoreAndReturnActionResult() {
    Mockito.when(
            idempotencySynchronousRepositoryPort.claim(IDEMPOTENCY_ID, REQUEST_FINGERPRINT))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    Assertions.assertThat(useCase.execute(command(() -> RESULT))).isEqualTo(RESULT);

    Mockito.verify(idempotencySynchronousRepositoryPort)
        .saveRequestSnapshot(
            Mockito.eq(IDEMPOTENCY_ID),
            Mockito.eq(REQUEST_FINGERPRINT),
            Mockito.any());
    Mockito.verify(idempotencySynchronousRepositoryPort)
        .complete(IDEMPOTENCY_ID, REQUEST_FINGERPRINT, RESULT);
  }

  @Test
  void executeShouldReplayStoredResultForCompletedClaim() {
    Mockito.when(
            idempotencySynchronousRepositoryPort.claim(IDEMPOTENCY_ID, REQUEST_FINGERPRINT))
        .thenReturn(IdempotencyClaimStatus.COMPLETED);
    Mockito.when(
            idempotencySynchronousRepositoryPort.getCompletedResult(
                IDEMPOTENCY_ID, REQUEST_FINGERPRINT, String.class))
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
    Mockito.when(
            idempotencySynchronousRepositoryPort.claim(IDEMPOTENCY_ID, REQUEST_FINGERPRINT))
        .thenReturn(IdempotencyClaimStatus.PROCESSING);

    Assertions.assertThatThrownBy(() -> useCase.execute(command(() -> RESULT)))
        .isInstanceOf(IdempotencyInProgressException.class)
        .hasMessageContaining(
            ExceptionMessage.SYNCHRONOUS_OPERATION_ALREADY_BEING_PROCESSED_MESSAGE
                + IDEMPOTENCY_ID);
  }

  @Test
  void executeShouldRejectUnsupportedClaimStatus() {
    Mockito.when(
            idempotencySynchronousRepositoryPort.claim(IDEMPOTENCY_ID, REQUEST_FINGERPRINT))
        .thenReturn(null);

    Assertions.assertThatThrownBy(() -> useCase.execute(command(() -> RESULT)))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(ExceptionMessage.UNSUPPORTED_IDEMPOTENCY_CLAIM_STATUS_MESSAGE);
  }

  @Test
  void executeShouldRethrowActionFailureAndSuppressReleaseFailure() {
    final IllegalArgumentException actionFailure =
        new IllegalArgumentException("action failed");
    final IllegalStateException releaseFailure = new IllegalStateException("release failed");
    Mockito.when(
            idempotencySynchronousRepositoryPort.claim(IDEMPOTENCY_ID, REQUEST_FINGERPRINT))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);
    Mockito.doThrow(releaseFailure)
        .when(idempotencySynchronousRepositoryPort)
        .release(IDEMPOTENCY_ID, REQUEST_FINGERPRINT);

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

    Mockito.verify(idempotencySynchronousRepositoryPort)
        .release(IDEMPOTENCY_ID, REQUEST_FINGERPRINT);
  }

  private ExecuteIdempotentSynchronousCommand<String> command(
      final java.util.function.Supplier<String> commandAction) {
    return ExecuteIdempotentSynchronousCommand.<String>builder()
        .idempotencyId(IDEMPOTENCY_ID)
        .requestFingerprint(REQUEST_FINGERPRINT)
        .requestSnapshot(
            new com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequestSnapshot(
                "POST", "/users", "{\"email\":\"test@example.com\"}"))
        .action(commandAction)
        .resultType(String.class)
        .build();
  }
}
