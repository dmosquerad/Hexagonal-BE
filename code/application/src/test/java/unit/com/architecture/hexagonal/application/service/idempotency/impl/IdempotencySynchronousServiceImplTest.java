package com.architecture.hexagonal.application.service.idempotency.impl;

import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyRequestTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyResultTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyResultValueTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyResult;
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
class IdempotencySynchronousServiceImplTest {

  @Mock private IdempotencySynchronousRepositoryPort idempotencySynchronousRepositoryPort;

  private IdempotencySynchronousServiceImpl idempotencySynchronousServiceImpl;

  @BeforeEach
  void setUp() {
    idempotencySynchronousServiceImpl =
        new IdempotencySynchronousServiceImpl(idempotencySynchronousRepositoryPort);
  }

  @Test
  void reserveShouldDelegateToRepository() {
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
    Mockito.when(idempotencySynchronousRepositoryPort.reserve(requestSnapshot)).thenReturn(true);

    Assertions.assertThat(idempotencySynchronousServiceImpl.reserve(requestSnapshot)).isTrue();
    Mockito.verify(idempotencySynchronousRepositoryPort).reserve(requestSnapshot);
  }

  @Test
  void saveShouldDelegateToRepository() {
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
    final String result = "result";
    idempotencySynchronousServiceImpl.save(requestSnapshot, result);

    Mockito.verify(idempotencySynchronousRepositoryPort).save(requestSnapshot, result);
  }

  @Test
  void findShouldDelegateToRepository() {
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
    final String result = "result";
    final Optional<IdempotencyResult<String>> expected =
        Optional.of(
            IdempotencyResultTestDataBuilder.<String>builder()
                .idempotencyKey(requestSnapshot.idempotencyId())
                .value(
                    IdempotencyResultValueTestDataBuilder.<String>builder()
                        .status(IdempotencyClaimStatus.COMPLETED)
                        .result(Optional.of(result))
                        .build())
                .build()
                .idempotencyResult());
    Mockito.when(idempotencySynchronousRepositoryPort.find(requestSnapshot, String.class))
        .thenReturn(expected);

    Assertions.assertThat(idempotencySynchronousServiceImpl.find(requestSnapshot, String.class))
        .isEqualTo(expected);
    Mockito.verify(idempotencySynchronousRepositoryPort).find(requestSnapshot, String.class);
  }

  @Test
  void deleteShouldDelegateToRepository() {
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
    idempotencySynchronousServiceImpl.delete(requestSnapshot);

    Mockito.verify(idempotencySynchronousRepositoryPort).delete(requestSnapshot);
  }

  @Test
  void releaseReservationAfterFailureShouldSuppressDeleteFailure() {
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
    final Exception actionFailure = new IllegalArgumentException();
    final IllegalStateException releaseFailure = new IllegalStateException();
    Mockito.doThrow(releaseFailure)
        .when(idempotencySynchronousRepositoryPort)
        .delete(requestSnapshot);

    idempotencySynchronousServiceImpl.releaseReservationAfterFailure(
        requestSnapshot, actionFailure);

    Assertions.assertThat(actionFailure.getSuppressed()).containsExactly(releaseFailure);
  }
}
