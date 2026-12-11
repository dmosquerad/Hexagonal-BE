package com.architecture.hexagonal.application.usecase.idempotency.process.impl;

import com.architecture.hexagonal.application.databuilder.model.command.idempotency.ExecuteIdempotentSynchronousCommandTestDataBuilder;
import com.architecture.hexagonal.application.exception.IdempotencyInProgressException;
import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentSynchronousCommand;
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencySynchronousServiceImpl;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.model.vo.exception.FailureType;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import java.util.Optional;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProcessIdempotentSynchronousUseCaseImplTest {

  @Mock IdempotencySynchronousServiceImpl idempotencySynchronousServiceImpl;

  ProcessIdempotentSynchronousUseCaseImpl<String, String> useCase;

  @BeforeEach
  void setUp() {
    useCase = new ProcessIdempotentSynchronousUseCaseImpl<>(idempotencySynchronousServiceImpl);
  }

  @Test
  void executeShouldStoreAndReturnActionResult() {
    final String result = "result";
    final ExecuteIdempotentSynchronousCommand<String, String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .action(() -> result)
            .build()
            .executeIdempotentSynchronousCommand();
    Mockito.when(
            idempotencySynchronousServiceImpl.claim(
                command.requestSnapshot(), command.resultType()))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    Assertions.assertThat(useCase.execute(command)).contains(result);

    Mockito.verify(idempotencySynchronousServiceImpl).complete(command.requestSnapshot(), result);
  }

  @Test
  void executeShouldReplayStoredObjectForCompletedClaim() {
    final String result = "result";
    final ExecuteIdempotentSynchronousCommand<String, String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .action(
                () -> {
                  throw new AssertionError();
                })
            .build()
            .executeIdempotentSynchronousCommand();
    Mockito.when(
            idempotencySynchronousServiceImpl.claim(
                command.requestSnapshot(), command.resultType()))
        .thenReturn(IdempotencyClaimStatus.COMPLETED);
    Mockito.when(
            idempotencySynchronousServiceImpl.getCompletedResult(
                command.requestSnapshot(), String.class))
        .thenReturn(Optional.of(result));

    Assertions.assertThat(useCase.execute(command)).contains(result);
  }

  @Test
  void executeShouldReturnEmptyWhenCompletedResultIsMissing() {
    final ExecuteIdempotentSynchronousCommand<String, String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .action(
                () -> {
                  throw new AssertionError();
                })
            .build()
            .executeIdempotentSynchronousCommand();
    Mockito.when(
            idempotencySynchronousServiceImpl.claim(
                command.requestSnapshot(), command.resultType()))
        .thenReturn(IdempotencyClaimStatus.COMPLETED);
    Mockito.when(
            idempotencySynchronousServiceImpl.getCompletedResult(
                command.requestSnapshot(), String.class))
        .thenReturn(Optional.empty());

    Assertions.assertThat(useCase.execute(command)).isEmpty();
  }

  @Test
  void executeShouldRetryOperationWhenClaimStatusIsError() {
    final String result = "result";
    final ExecuteIdempotentSynchronousCommand<String, String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .action(() -> result)
            .build()
            .executeIdempotentSynchronousCommand();
    Mockito.when(
            idempotencySynchronousServiceImpl.claim(
                command.requestSnapshot(), command.resultType()))
        .thenReturn(IdempotencyClaimStatus.ERROR);

    Assertions.assertThat(useCase.execute(command)).contains(result);

    Mockito.verify(idempotencySynchronousServiceImpl).complete(command.requestSnapshot(), result);
  }

  @Test
  void executeShouldRejectRequestAlreadyProcessing() {
    final ExecuteIdempotentSynchronousCommand<String, String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .build()
            .executeIdempotentSynchronousCommand();
    Mockito.when(
            idempotencySynchronousServiceImpl.claim(
                command.requestSnapshot(), command.resultType()))
        .thenReturn(IdempotencyClaimStatus.PROCESSING);

    Assertions.assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IdempotencyInProgressException.class)
        .hasFieldOrPropertyWithValue("failureType", FailureType.RETRYABLE)
        .hasMessageContaining(
            ExceptionMessage.SYNCHRONOUS_OPERATION_ALREADY_BEING_PROCESSED_MESSAGE
                + command.requestSnapshot().idempotencyId());
  }

  @Test
  void executeShouldReleaseClaimAndRethrowWhenActionFails() {
    final ExecuteIdempotentSynchronousCommand<String, String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .action(
                () -> {
                  throw new IllegalArgumentException();
                })
            .build()
            .executeIdempotentSynchronousCommand();
    Mockito.when(
            idempotencySynchronousServiceImpl.claim(
                command.requestSnapshot(), command.resultType()))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    Assertions.assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalArgumentException.class);

    Mockito.verify(idempotencySynchronousServiceImpl).release(command.requestSnapshot());
  }
}
