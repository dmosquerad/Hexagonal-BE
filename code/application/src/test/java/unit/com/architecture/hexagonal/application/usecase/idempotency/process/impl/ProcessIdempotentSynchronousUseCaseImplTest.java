package com.architecture.hexagonal.application.usecase.idempotency.process.impl;

import com.architecture.hexagonal.application.databuilder.model.command.idempotency.ExecuteIdempotentSynchronousCommandTestDataBuilder;
import com.architecture.hexagonal.application.exception.IdempotencyInProgressException;
import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentSynchronousCommand;
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencySynchronousServiceImpl;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyResultTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyResultValueTestDataBuilder;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.exception.IdempotencyRequestMismatchException;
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
    Mockito.when(idempotencySynchronousServiceImpl.reserve(command.requestSnapshot()))
        .thenReturn(true);

    Assertions.assertThat(useCase.execute(command)).contains(result);

    Mockito.verify(idempotencySynchronousServiceImpl).save(command.requestSnapshot(), result);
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
    Mockito.when(idempotencySynchronousServiceImpl.reserve(command.requestSnapshot()))
        .thenReturn(false);
    Mockito.when(idempotencySynchronousServiceImpl.find(command.requestSnapshot(), String.class))
        .thenReturn(
            Optional.of(
                IdempotencyResultTestDataBuilder.<String>builder()
                    .idempotencyKey(command.requestSnapshot().idempotencyId())
                    .value(
                        IdempotencyResultValueTestDataBuilder.<String>builder()
                            .status(IdempotencyClaimStatus.COMPLETED)
                            .result(Optional.of(result))
                            .build())
                    .build()
                    .idempotencyResult()));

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
    Mockito.when(idempotencySynchronousServiceImpl.reserve(command.requestSnapshot()))
        .thenReturn(false);
    Mockito.when(idempotencySynchronousServiceImpl.find(command.requestSnapshot(), String.class))
        .thenReturn(
            Optional.of(
                IdempotencyResultTestDataBuilder.<String>builder()
                    .idempotencyKey(command.requestSnapshot().idempotencyId())
                    .value(
                        IdempotencyResultValueTestDataBuilder.<String>builder()
                            .status(IdempotencyClaimStatus.COMPLETED)
                            .build())
                    .build()
                    .idempotencyResult()));

    Assertions.assertThat(useCase.execute(command)).isEmpty();
  }

  @Test
  void executeShouldPropagateClaimFailureWithoutRunningAction() {
    final ExecuteIdempotentSynchronousCommand<String, String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .action(
                () -> {
                  throw new AssertionError();
                })
            .build()
            .executeIdempotentSynchronousCommand();
    Mockito.when(idempotencySynchronousServiceImpl.reserve(command.requestSnapshot()))
        .thenThrow(new IllegalStateException());

    Assertions.assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalStateException.class);

    Mockito.verify(idempotencySynchronousServiceImpl, Mockito.never())
        .save(Mockito.any(), Mockito.any());
    Mockito.verify(idempotencySynchronousServiceImpl, Mockito.never())
        .releaseReservationAfterFailure(
            Mockito.eq(command.requestSnapshot()), Mockito.any(Exception.class));
  }

  @Test
  void executeShouldRunActionWhenReservationCannotBeFound() {
    final String result = "result";
    final ExecuteIdempotentSynchronousCommand<String, String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .action(() -> result)
            .build()
            .executeIdempotentSynchronousCommand();
    Mockito.when(idempotencySynchronousServiceImpl.reserve(command.requestSnapshot()))
        .thenReturn(false);
    Mockito.when(idempotencySynchronousServiceImpl.find(command.requestSnapshot(), String.class))
        .thenReturn(Optional.empty());

    Assertions.assertThat(useCase.execute(command)).contains(result);

    Mockito.verify(idempotencySynchronousServiceImpl).save(command.requestSnapshot(), result);
  }

  @Test
  void executeShouldRejectRequestAlreadyProcessing() {
    final ExecuteIdempotentSynchronousCommand<String, String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .build()
            .executeIdempotentSynchronousCommand();
    Mockito.when(idempotencySynchronousServiceImpl.reserve(command.requestSnapshot()))
        .thenReturn(false);
    Mockito.when(
            idempotencySynchronousServiceImpl.find(command.requestSnapshot(), command.resultType()))
        .thenReturn(
            Optional.of(
                IdempotencyResultTestDataBuilder.<String>builder()
                    .idempotencyKey(command.requestSnapshot().idempotencyId())
                    .value(
                        IdempotencyResultValueTestDataBuilder.<String>builder()
                            .status(IdempotencyClaimStatus.PROCESSING)
                            .build())
                    .build()
                    .idempotencyResult()));

    Assertions.assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IdempotencyInProgressException.class)
        .hasFieldOrPropertyWithValue("failureType", FailureType.RETRYABLE)
        .hasMessageContaining(
            ExceptionMessage.IDEMPOTENCY_OPERATION_ALREADY_BEING_PROCESSED_MESSAGE
                + command.requestSnapshot().idempotencyId());
  }

  @Test
  void executeShouldRejectRequestWithDifferentBody() {
    final ExecuteIdempotentSynchronousCommand<String, String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .action(
                () -> {
                  throw new AssertionError();
                })
            .build()
            .executeIdempotentSynchronousCommand();
    Mockito.when(idempotencySynchronousServiceImpl.reserve(command.requestSnapshot()))
        .thenReturn(false);
    Mockito.when(
            idempotencySynchronousServiceImpl.find(command.requestSnapshot(), command.resultType()))
        .thenReturn(
            Optional.of(
                IdempotencyResultTestDataBuilder.<String>builder()
                    .idempotencyKey(command.requestSnapshot().idempotencyId())
                    .value(
                        IdempotencyResultValueTestDataBuilder.<String>builder()
                            .status(IdempotencyClaimStatus.REQUEST_MISMATCH)
                            .build())
                    .build()
                    .idempotencyResult()));

    Assertions.assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IdempotencyRequestMismatchException.class)
        .hasMessage(
            ExceptionMessage.IDEMPOTENCY_REQUEST_MISMATCH_MESSAGE
                + command.requestSnapshot().idempotencyId());
  }

  @Test
  void executeShouldRejectRequestAlreadyClaimed() {
    final ExecuteIdempotentSynchronousCommand<String, String> command =
        ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
            .action(
                () -> {
                  throw new AssertionError();
                })
            .build()
            .executeIdempotentSynchronousCommand();
    Mockito.when(idempotencySynchronousServiceImpl.reserve(command.requestSnapshot()))
        .thenReturn(false);
    Mockito.when(
            idempotencySynchronousServiceImpl.find(command.requestSnapshot(), command.resultType()))
        .thenReturn(
            Optional.of(
                IdempotencyResultTestDataBuilder.<String>builder()
                    .idempotencyKey(command.requestSnapshot().idempotencyId())
                    .value(
                        IdempotencyResultValueTestDataBuilder.<String>builder()
                            .status(IdempotencyClaimStatus.CLAIMED)
                            .build())
                    .build()
                    .idempotencyResult()));

    Assertions.assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IdempotencyInProgressException.class);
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
    Mockito.when(idempotencySynchronousServiceImpl.reserve(command.requestSnapshot()))
        .thenReturn(true);

    Assertions.assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalArgumentException.class);

    Mockito.verify(idempotencySynchronousServiceImpl)
        .releaseReservationAfterFailure(
            Mockito.eq(command.requestSnapshot()), Mockito.any(Exception.class));
  }
}
