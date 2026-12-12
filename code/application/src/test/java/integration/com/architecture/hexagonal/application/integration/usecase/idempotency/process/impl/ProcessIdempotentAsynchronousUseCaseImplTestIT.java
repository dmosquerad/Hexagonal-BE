package com.architecture.hexagonal.application.integration.usecase.idempotency.process.impl;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.architecture.hexagonal.application.exception.IdempotencyInProgressException;
import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentAsynchronousCommand;
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencyServiceImpl;
import com.architecture.hexagonal.application.usecase.idempotency.process.impl.ProcessIdempotentAsynchronousUseCaseImpl;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencyRepositoryWritePort;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProcessIdempotentAsynchronousUseCaseImplTestIT {

  private static final UUID IDEMPOTENCY_ID =
      UUID.fromString("00000000-0000-0000-0000-000000000001");

  @Mock private IdempotencyRepositoryWritePort idempotencyRepositoryWritePort;
  @Mock private Runnable action;

  private ProcessIdempotentAsynchronousUseCaseImpl useCase;

  @BeforeEach
  void setUp() {
    useCase =
        new ProcessIdempotentAsynchronousUseCaseImpl(
            new IdempotencyServiceImpl(idempotencyRepositoryWritePort));
  }

  @Test
  void executeShouldCompleteClaimAfterActionSucceeds() {
    when(idempotencyRepositoryWritePort.claim(IDEMPOTENCY_ID))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    useCase.execute(command());

    verify(action).run();
    verify(idempotencyRepositoryWritePort).complete(IDEMPOTENCY_ID);
  }

  @Test
  void executeShouldSkipCompletedOperation() {
    when(idempotencyRepositoryWritePort.claim(IDEMPOTENCY_ID))
        .thenReturn(IdempotencyClaimStatus.COMPLETED);

    useCase.execute(command());

    Mockito.verifyNoInteractions(action);
    Mockito.verify(idempotencyRepositoryWritePort).claim(IDEMPOTENCY_ID);
  }

  @Test
  void executeShouldRejectOperationAlreadyProcessing() {
    when(idempotencyRepositoryWritePort.claim(IDEMPOTENCY_ID))
        .thenReturn(IdempotencyClaimStatus.PROCESSING);

    assertThatThrownBy(() -> useCase.execute(command()))
        .isInstanceOf(IdempotencyInProgressException.class)
        .hasMessageContaining(
            ExceptionMessage.ASYNCHRONOUS_OPERATION_ALREADY_BEING_PROCESSED_MESSAGE
                + IDEMPOTENCY_ID);

    Mockito.verifyNoInteractions(action);
  }

  @Test
  void executeShouldRejectUnsupportedClaimStatus() {
    when(idempotencyRepositoryWritePort.claim(IDEMPOTENCY_ID)).thenReturn(null);

    assertThatThrownBy(() -> useCase.execute(command()))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(ExceptionMessage.UNSUPPORTED_IDEMPOTENCY_CLAIM_STATUS_MESSAGE);

    Mockito.verifyNoInteractions(action);
  }

  @Test
  void executeShouldRethrowActionFailureAndSuppressReleaseFailure() {
    final IllegalArgumentException actionFailure =
        new IllegalArgumentException("action failed");
    final IllegalStateException releaseFailure = new IllegalStateException("release failed");
    final Runnable failingAction =
        () -> {
          throw actionFailure;
        };
    when(idempotencyRepositoryWritePort.claim(IDEMPOTENCY_ID))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);
    doThrow(releaseFailure).when(idempotencyRepositoryWritePort).release(IDEMPOTENCY_ID);

    assertThatThrownBy(() -> useCase.execute(command(failingAction)))
        .isSameAs(actionFailure)
        .satisfies(
            failure ->
                org.assertj.core.api.Assertions.assertThat(failure.getSuppressed())
                    .containsExactly(releaseFailure));

    verify(idempotencyRepositoryWritePort).release(IDEMPOTENCY_ID);
  }

  private ExecuteIdempotentAsynchronousCommand command() {
    return command(action);
  }

  private ExecuteIdempotentAsynchronousCommand command(final Runnable commandAction) {
    return ExecuteIdempotentAsynchronousCommand.builder()
        .idempotencyId(IDEMPOTENCY_ID)
        .action(commandAction)
        .build();
  }
}
