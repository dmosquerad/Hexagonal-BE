package com.architecture.hexagonal.application.integration.usecase.idempotency.process.impl;

import com.architecture.hexagonal.application.databuilder.model.command.idempotency.ExecuteIdempotentAsynchronousCommandTestDataBuilder;
import com.architecture.hexagonal.application.exception.IdempotencyInProgressException;
import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentAsynchronousCommand;
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencyAsynchronousServiceImpl;
import com.architecture.hexagonal.application.usecase.idempotency.process.impl.ProcessIdempotentAsynchronousUseCaseImpl;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyResultTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyResultValueTestDataBuilder;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencyAsynchronousRepositoryPort;
import java.util.Optional;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig(
    {ProcessIdempotentAsynchronousUseCaseImpl.class, IdempotencyAsynchronousServiceImpl.class})
class ProcessIdempotentAsynchronousUseCaseImplTestIT {

  @MockitoBean private IdempotencyAsynchronousRepositoryPort idempotencyAsynchronousRepositoryPort;
  private final Runnable action = Mockito.mock(Runnable.class);
  @Autowired private ProcessIdempotentAsynchronousUseCaseImpl useCase;

  @Test
  void executeShouldRejectCommandWithoutIdempotencyId() {
    Assertions.assertThatThrownBy(
            () ->
                ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
                    .idempotencyId(null)
                    .build()
                    .executeIdempotentAsynchronousCommand())
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void executeShouldRejectCommandWithoutAction() {
    Assertions.assertThatThrownBy(
            () ->
                ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
                    .action(null)
                    .build()
                    .executeIdempotentAsynchronousCommand())
        .isInstanceOf(IllegalArgumentException.class);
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
    Mockito.when(idempotencyAsynchronousRepositoryPort.reserve(idempotencyId)).thenReturn(true);

    useCase.execute(command);

    Mockito.verify(action).run();
    Mockito.verify(idempotencyAsynchronousRepositoryPort).save(idempotencyId);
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
    Mockito.when(idempotencyAsynchronousRepositoryPort.reserve(idempotencyId)).thenReturn(false);
    Mockito.when(idempotencyAsynchronousRepositoryPort.find(idempotencyId))
        .thenReturn(
            Optional.of(
                IdempotencyResultTestDataBuilder.<Void>builder()
                    .idempotencyKey(idempotencyId)
                    .value(
                        IdempotencyResultValueTestDataBuilder.<Void>builder()
                            .status(IdempotencyClaimStatus.COMPLETED)
                            .build())
                    .build()
                    .idempotencyResult()));

    useCase.execute(command);

    Mockito.verifyNoInteractions(action);
    Mockito.verify(idempotencyAsynchronousRepositoryPort).find(idempotencyId);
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
    Mockito.when(idempotencyAsynchronousRepositoryPort.reserve(idempotencyId)).thenReturn(false);
    Mockito.when(idempotencyAsynchronousRepositoryPort.find(idempotencyId))
        .thenReturn(
            Optional.of(
                IdempotencyResultTestDataBuilder.<Void>builder()
                    .idempotencyKey(idempotencyId)
                    .value(
                        IdempotencyResultValueTestDataBuilder.<Void>builder()
                            .status(IdempotencyClaimStatus.PROCESSING)
                            .build())
                    .build()
                    .idempotencyResult()));

    Assertions.assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IdempotencyInProgressException.class)
        .hasMessageContaining(
            ExceptionMessage.IDEMPOTENCY_OPERATION_ALREADY_BEING_PROCESSED_MESSAGE
                + idempotencyId);

    Mockito.verifyNoInteractions(action);
  }

  @Test
  void executeShouldRethrowActionFailureAndSuppressReleaseFailure() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000005");
    final IllegalArgumentException actionFailure =
        new IllegalArgumentException();
    final IllegalStateException releaseFailure = new IllegalStateException();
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
    Mockito.when(idempotencyAsynchronousRepositoryPort.reserve(idempotencyId)).thenReturn(true);
    Mockito.doThrow(releaseFailure)
        .when(idempotencyAsynchronousRepositoryPort)
        .delete(idempotencyId);

    Assertions.assertThatThrownBy(() -> useCase.execute(command))
        .isSameAs(actionFailure)
        .satisfies(
            failure ->
                Assertions.assertThat(failure.getSuppressed())
                    .containsExactly(releaseFailure));

    Mockito.verify(idempotencyAsynchronousRepositoryPort).delete(idempotencyId);
  }
}
