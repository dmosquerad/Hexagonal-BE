package com.architecture.hexagonal.application.service.idempotency.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyRequestTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencySynchronousRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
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
  void saveRequestSnapshotShouldDelegateToRepository() {
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder().build().idempotencyRequest();
    idempotencySynchronousServiceImpl.saveRequestSnapshot(requestSnapshot);

    verify(idempotencySynchronousRepositoryPort).saveRequestSnapshot(requestSnapshot);
  }

  @Test
  void claimShouldDelegateToRepository() {
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder().build().idempotencyRequest();
    when(idempotencySynchronousRepositoryPort.claim(requestSnapshot))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    assertThat(idempotencySynchronousServiceImpl.claim(requestSnapshot))
        .isEqualTo(IdempotencyClaimStatus.CLAIMED);
    verify(idempotencySynchronousRepositoryPort).claim(requestSnapshot);
  }

  @Test
  void completeShouldDelegateToRepository() {
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder().build().idempotencyRequest();
    final String result = "result";
    idempotencySynchronousServiceImpl.complete(requestSnapshot, result);

    verify(idempotencySynchronousRepositoryPort).complete(requestSnapshot, result);
  }

  @Test
  void getCompletedResultShouldDelegateToRepository() {
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder().build().idempotencyRequest();
    final String result = "result";
    when(idempotencySynchronousRepositoryPort.getCompletedResult(requestSnapshot, String.class))
        .thenReturn(result);

    assertThat(idempotencySynchronousServiceImpl.getCompletedResult(requestSnapshot, String.class))
        .isEqualTo(result);
    verify(idempotencySynchronousRepositoryPort).getCompletedResult(requestSnapshot, String.class);
  }

  @Test
  void releaseShouldDelegateToRepository() {
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder().build().idempotencyRequest();
    idempotencySynchronousServiceImpl.release(requestSnapshot);

    verify(idempotencySynchronousRepositoryPort).release(requestSnapshot);
  }
}
