package com.architecture.hexagonal.application.usecase.idempotency.process.impl;

import com.architecture.hexagonal.application.databuilder.model.command.idempotency.ExecuteIdempotentAsynchronousCommandTestDataBuilder;
import com.architecture.hexagonal.application.exception.IdempotencyInProgressException;
import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentAsynchronousCommand;
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencyAsynchronousServiceImpl;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyResultTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyResultValueTestDataBuilder;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.exception.InvalidIdempotencyStatusException;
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
    Mockito.when(idempotencyAsynchronousServiceImpl.reserve(command.idempotencyId()))
        .thenReturn(true);

    useCase.execute(command);

    Mockito.verify(action).run();
    Mockito.verify(idempotencyAsynchronousServiceImpl).save(command.idempotencyId());
  }

  @Test
  void executeShouldSkipCompletedAsynchronousOperation() {
    final ExecuteIdempotentAsynchronousCommand command =
        ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
            .action(action)
            .build()
            .executeIdempotentAsynchronousCommand();
    Mockito.when(idempotencyAsynchronousServiceImpl.reserve(command.idempotencyId()))
        .thenReturn(false);
    Mockito.when(idempotencyAsynchronousServiceImpl.find(command.idempotencyId()))
        .thenReturn(
            Optional.of(
                IdempotencyResultTestDataBuilder.<Void>builder()
                    .idempotencyKey(command.idempotencyId())
                    .value(
                        IdempotencyResultValueTestDataBuilder.<Void>builder()
                            .status(IdempotencyClaimStatus.COMPLETED)
                            .build())
                    .build()
                    .idempotencyResult()));

    useCase.execute(command);

    Mockito.verifyNoInteractions(action);
  }

  @Test
  void executeShouldPropagateClaimFailureWithoutRunningAction() {
    final ExecuteIdempotentAsynchronousCommand command =
        ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
            .action(action)
            .build()
            .executeIdempotentAsynchronousCommand();
    Mockito.when(idempotencyAsynchronousServiceImpl.reserve(command.idempotencyId()))
        .thenThrow(new IllegalStateException());

    Assertions.assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalStateException.class);

    Mockito.verifyNoInteractions(action);
    Mockito.verify(idempotencyAsynchronousServiceImpl, Mockito.never())
        .save(command.idempotencyId());
    Mockito.verify(idempotencyAsynchronousServiceImpl, Mockito.never())
        .releaseReservationAfterFailure(
            Mockito.eq(command.idempotencyId()), Mockito.any(Exception.class));
  }

  @Test
  void executeShouldRunActionWhenReservationCannotBeFound() {
    final ExecuteIdempotentAsynchronousCommand command =
        ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
            .action(action)
            .build()
            .executeIdempotentAsynchronousCommand();
    Mockito.when(idempotencyAsynchronousServiceImpl.reserve(command.idempotencyId()))
        .thenReturn(false);
    Mockito.when(idempotencyAsynchronousServiceImpl.find(command.idempotencyId()))
        .thenReturn(Optional.empty());

    useCase.execute(command);

    Mockito.verify(action).run();
    Mockito.verify(idempotencyAsynchronousServiceImpl).save(command.idempotencyId());
  }

  @Test
  void executeShouldRejectAsynchronousOperationAlreadyProcessing() {
    final ExecuteIdempotentAsynchronousCommand command =
        ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
            .action(action)
            .build()
            .executeIdempotentAsynchronousCommand();
    Mockito.when(idempotencyAsynchronousServiceImpl.reserve(command.idempotencyId()))
        .thenReturn(false);
    Mockito.when(idempotencyAsynchronousServiceImpl.find(command.idempotencyId()))
        .thenReturn(
            Optional.of(
                IdempotencyResultTestDataBuilder.<Void>builder()
                    .idempotencyKey(command.idempotencyId())
                    .value(
                        IdempotencyResultValueTestDataBuilder.<Void>builder()
                            .status(IdempotencyClaimStatus.PROCESSING)
                            .build())
                    .build()
                    .idempotencyResult()));

    Assertions.assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IdempotencyInProgressException.class)
        .hasFieldOrPropertyWithValue("failureType", FailureType.RETRYABLE)
        .hasMessageContaining(
            ExceptionMessage.IDEMPOTENCY_OPERATION_ALREADY_BEING_PROCESSED_MESSAGE
                + command.idempotencyId());

    Mockito.verifyNoInteractions(action);
  }

  @Test
  void executeShouldRejectAsynchronousOperationAlreadyClaimed() {
    final ExecuteIdempotentAsynchronousCommand command =
        ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
            .action(action)
            .build()
            .executeIdempotentAsynchronousCommand();
    Mockito.when(idempotencyAsynchronousServiceImpl.reserve(command.idempotencyId()))
        .thenReturn(false);
    Mockito.when(idempotencyAsynchronousServiceImpl.find(command.idempotencyId()))
        .thenReturn(
            Optional.of(
                IdempotencyResultTestDataBuilder.<Void>builder()
                    .idempotencyKey(command.idempotencyId())
                    .value(
                        IdempotencyResultValueTestDataBuilder.<Void>builder()
                            .status(IdempotencyClaimStatus.CLAIMED)
                            .build())
                    .build()
                    .idempotencyResult()));

    Assertions.assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IdempotencyInProgressException.class);

    Mockito.verifyNoInteractions(action);
  }

  @Test
  void executeShouldRejectInvalidAsynchronousStatus() {
    final ExecuteIdempotentAsynchronousCommand command =
        ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
            .action(action)
            .build()
            .executeIdempotentAsynchronousCommand();
    Mockito.when(idempotencyAsynchronousServiceImpl.reserve(command.idempotencyId()))
        .thenReturn(false);
    Mockito.when(idempotencyAsynchronousServiceImpl.find(command.idempotencyId()))
        .thenReturn(
            Optional.of(
                IdempotencyResultTestDataBuilder.<Void>builder()
                    .idempotencyKey(command.idempotencyId())
                    .value(
                        IdempotencyResultValueTestDataBuilder.<Void>builder()
                            .status(IdempotencyClaimStatus.REQUEST_MISMATCH)
                            .build())
                    .build()
                    .idempotencyResult()));

    Assertions.assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(InvalidIdempotencyStatusException.class)
        .hasMessage(
            ExceptionMessage.INVALID_ASYNCHRONOUS_IDEMPOTENCY_STATUS_MESSAGE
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
    Mockito.when(idempotencyAsynchronousServiceImpl.reserve(command.idempotencyId()))
        .thenReturn(true);

    Assertions.assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalArgumentException.class);
    ;

    Mockito.verify(idempotencyAsynchronousServiceImpl)
        .releaseReservationAfterFailure(
            Mockito.eq(command.idempotencyId()), Mockito.any(Exception.class));
  }
}
