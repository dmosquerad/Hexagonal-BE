package com.architecture.hexagonal.application.service.idempotency.impl;

import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyRequestTestDataBuilder;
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
class IdempotencySynchronousServiceImplTest {

  @Mock private IdempotencySynchronousRepositoryPort idempotencySynchronousRepositoryPort;

  private IdempotencySynchronousServiceImpl idempotencySynchronousServiceImpl;

  @BeforeEach
  void setUp() {
    idempotencySynchronousServiceImpl =
        new IdempotencySynchronousServiceImpl(idempotencySynchronousRepositoryPort);
  }

  @Test
  void claimShouldDelegateToRepository() {
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
    Mockito.when(idempotencySynchronousRepositoryPort.claim(requestSnapshot, String.class))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    Assertions.assertThat(idempotencySynchronousServiceImpl.claim(requestSnapshot, String.class))
        .isEqualTo(IdempotencyClaimStatus.CLAIMED);
    Mockito.verify(idempotencySynchronousRepositoryPort).claim(requestSnapshot, String.class);
  }

  @Test
  void completeShouldDelegateToRepository() {
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
    final String result = "result";
    idempotencySynchronousServiceImpl.complete(requestSnapshot, result);

    Mockito.verify(idempotencySynchronousRepositoryPort).complete(requestSnapshot, result);
  }

  @Test
  void getCompletedResultShouldDelegateToRepository() {
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
    final String result = "result";
    Mockito.when(
            idempotencySynchronousRepositoryPort.getCompletedResult(requestSnapshot, String.class))
        .thenReturn(Optional.of(result));

    Assertions.assertThat(
            idempotencySynchronousServiceImpl.getCompletedResult(requestSnapshot, String.class))
        .contains(result);
    Mockito.verify(idempotencySynchronousRepositoryPort)
        .getCompletedResult(requestSnapshot, String.class);
  }

  @Test
  void releaseShouldDelegateToRepository() {
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
    idempotencySynchronousServiceImpl.release(requestSnapshot);

    Mockito.verify(idempotencySynchronousRepositoryPort).release(requestSnapshot);
  }
}
