package com.architecture.hexagonal.application.service.idempotency.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyRequestTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencySynchronousRepositoryPort;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IdempotencySynchronousServiceImplTest {

  private static final String RESULT = "result";
  private static final IdempotencyRequest REQUEST_SNAPSHOT =
      IdempotencyRequestTestDataBuilder.builder().build().idempotencyRequest();
  private static final UUID IDEMPOTENCY_ID =
      UUID.fromString("00000000-0000-0000-0000-000000000001");

  @Mock private IdempotencySynchronousRepositoryPort idempotencySynchronousRepositoryPort;

  private IdempotencySynchronousServiceImpl idempotencySynchronousServiceImpl;

  @BeforeEach
  void setUp() {
    idempotencySynchronousServiceImpl =
        new IdempotencySynchronousServiceImpl(idempotencySynchronousRepositoryPort);
  }

  @Test
  void saveRequestSnapshotShouldDelegateToRepository() {
    idempotencySynchronousServiceImpl.saveRequestSnapshot(IDEMPOTENCY_ID, REQUEST_SNAPSHOT);

    verify(idempotencySynchronousRepositoryPort)
        .saveRequestSnapshot(IDEMPOTENCY_ID, REQUEST_SNAPSHOT);
  }

  @Test
  void claimShouldDelegateToRepository() {
    when(idempotencySynchronousRepositoryPort.claim(IDEMPOTENCY_ID, REQUEST_SNAPSHOT))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    assertThat(idempotencySynchronousServiceImpl.claim(IDEMPOTENCY_ID, REQUEST_SNAPSHOT))
        .isEqualTo(IdempotencyClaimStatus.CLAIMED);
    verify(idempotencySynchronousRepositoryPort).claim(IDEMPOTENCY_ID, REQUEST_SNAPSHOT);
  }

  @Test
  void completeShouldDelegateToRepository() {
    idempotencySynchronousServiceImpl.complete(IDEMPOTENCY_ID, REQUEST_SNAPSHOT, RESULT);

    verify(idempotencySynchronousRepositoryPort).complete(IDEMPOTENCY_ID, REQUEST_SNAPSHOT, RESULT);
  }

  @Test
  void getCompletedResultShouldDelegateToRepository() {
    when(idempotencySynchronousRepositoryPort.getCompletedResult(
            IDEMPOTENCY_ID, REQUEST_SNAPSHOT, String.class))
        .thenReturn(RESULT);

    assertThat(
            idempotencySynchronousServiceImpl.getCompletedResult(
                IDEMPOTENCY_ID, REQUEST_SNAPSHOT, String.class))
        .isEqualTo(RESULT);
    verify(idempotencySynchronousRepositoryPort)
        .getCompletedResult(IDEMPOTENCY_ID, REQUEST_SNAPSHOT, String.class);
  }

  @Test
  void releaseShouldDelegateToRepository() {
    idempotencySynchronousServiceImpl.release(IDEMPOTENCY_ID, REQUEST_SNAPSHOT);

    verify(idempotencySynchronousRepositoryPort).release(IDEMPOTENCY_ID, REQUEST_SNAPSHOT);
  }
}
