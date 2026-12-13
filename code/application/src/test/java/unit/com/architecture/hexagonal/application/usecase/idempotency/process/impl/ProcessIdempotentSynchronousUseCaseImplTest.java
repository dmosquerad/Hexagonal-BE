package com.architecture.hexagonal.application.usecase.idempotency.process.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.architecture.hexagonal.application.databuilder.model.command.idempotency.ExecuteIdempotentSynchronousCommandTestDataBuilder;
import com.architecture.hexagonal.application.exception.IdempotencyInProgressException;
import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentSynchronousCommand;
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencySynchronousServiceImpl;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.model.vo.exception.FailureType;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProcessIdempotentSynchronousUseCaseImplTest {

  static final String RESULT = "result";

  @Mock IdempotencySynchronousServiceImpl idempotencySynchronousServiceImpl;

  ProcessIdempotentSynchronousUseCaseImpl useCase;

  @BeforeEach
  void setUp() {
    useCase = new ProcessIdempotentSynchronousUseCaseImpl(idempotencySynchronousServiceImpl);
  }

  @Test
  void executeShouldStoreAndReturnActionResult() {
    final ExecuteIdempotentSynchronousCommand<String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .action(() -> RESULT)
            .build()
            .executeIdempotentSynchronousCommand();
    when(idempotencySynchronousServiceImpl.claim(
            command.idempotencyId(), command.requestFingerprint()))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    assertThat(useCase.execute(command)).isEqualTo(RESULT);

    verify(idempotencySynchronousServiceImpl)
        .saveRequestSnapshot(
            command.idempotencyId(), command.requestFingerprint(), command.requestSnapshot());
    verify(idempotencySynchronousServiceImpl)
        .complete(command.idempotencyId(), command.requestFingerprint(), RESULT);
  }

  @Test
  void executeShouldReplayStoredObjectForCompletedClaim() {
    final ExecuteIdempotentSynchronousCommand<String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .action(
                () -> {
                  throw new AssertionError("Action should not run for a completed claim");
                })
            .build()
            .executeIdempotentSynchronousCommand();
    when(idempotencySynchronousServiceImpl.claim(
            command.idempotencyId(), command.requestFingerprint()))
        .thenReturn(IdempotencyClaimStatus.COMPLETED);
    when(idempotencySynchronousServiceImpl.getCompletedResult(
            command.idempotencyId(), command.requestFingerprint(), String.class))
        .thenReturn(RESULT);

    assertThat(useCase.execute(command)).isEqualTo(RESULT);
  }

  @Test
  void executeShouldRejectRequestAlreadyProcessing() {
    final ExecuteIdempotentSynchronousCommand<String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .build()
            .executeIdempotentSynchronousCommand();
    when(idempotencySynchronousServiceImpl.claim(
            command.idempotencyId(), command.requestFingerprint()))
        .thenReturn(IdempotencyClaimStatus.PROCESSING);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IdempotencyInProgressException.class)
        .hasFieldOrPropertyWithValue("failureType", FailureType.RETRYABLE)
        .hasMessageContaining(
            ExceptionMessage.SYNCHRONOUS_OPERATION_ALREADY_BEING_PROCESSED_MESSAGE
                + command.idempotencyId());
  }

  @Test
  void executeShouldRejectUnsupportedClaimStatus() {
    final ExecuteIdempotentSynchronousCommand<String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .build()
            .executeIdempotentSynchronousCommand();
    when(idempotencySynchronousServiceImpl.claim(
            command.idempotencyId(), command.requestFingerprint()))
        .thenReturn(null);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(ExceptionMessage.UNSUPPORTED_IDEMPOTENCY_CLAIM_STATUS_MESSAGE);
  }

  @Test
  void executeShouldReleaseClaimAndRethrowWhenActionFails() {
    final ExecuteIdempotentSynchronousCommand<String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .action(
                () -> {
                  throw new IllegalArgumentException("action failed");
                })
            .build()
            .executeIdempotentSynchronousCommand();
    when(idempotencySynchronousServiceImpl.claim(
            command.idempotencyId(), command.requestFingerprint()))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("action failed");

    verify(idempotencySynchronousServiceImpl)
        .release(command.idempotencyId(), command.requestFingerprint());
  }
}
