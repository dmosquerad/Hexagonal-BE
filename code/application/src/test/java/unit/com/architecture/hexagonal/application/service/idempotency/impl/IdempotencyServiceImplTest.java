package com.architecture.hexagonal.application.service.idempotency.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencyRepositoryWritePort;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IdempotencyServiceImplTest {

  static final String RESULT = "result";

  private static final UUID IDEMPOTENCY_ID =
      UUID.fromString("00000000-0000-0000-0000-000000000001");

  @Mock private IdempotencyRepositoryWritePort idempotencyRepositoryWritePort;

  private IdempotencyServiceImpl idempotencyServiceImpl;

  @BeforeEach
  void setUp() {
    idempotencyServiceImpl = new IdempotencyServiceImpl(idempotencyRepositoryWritePort);
  }

  @Test
  void claimShouldDelegateToRepository() {
    when(idempotencyRepositoryWritePort.claim(IDEMPOTENCY_ID))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    assertThat(idempotencyServiceImpl.claim(IDEMPOTENCY_ID))
        .isEqualTo(IdempotencyClaimStatus.CLAIMED);

    verify(idempotencyRepositoryWritePort).claim(IDEMPOTENCY_ID);
  }

  @Test
  void releaseShouldDelegateToRepository() {
    idempotencyServiceImpl.release(IDEMPOTENCY_ID);

    verify(idempotencyRepositoryWritePort).release(IDEMPOTENCY_ID);
  }

  @Test
  void completeShouldDelegateToRepository() {
    idempotencyServiceImpl.complete(IDEMPOTENCY_ID);

    verify(idempotencyRepositoryWritePort).complete(IDEMPOTENCY_ID);
  }

  @Test
  void completeWithResultShouldDelegateToRepository() {
    idempotencyServiceImpl.complete(IDEMPOTENCY_ID, RESULT);

    verify(idempotencyRepositoryWritePort).complete(IDEMPOTENCY_ID, RESULT);
  }

  @Test
  void getCompletedResultShouldDelegateToRepository() {
    when(idempotencyRepositoryWritePort.getCompletedResult(IDEMPOTENCY_ID, String.class))
        .thenReturn(RESULT);

    assertThat(idempotencyServiceImpl.getCompletedResult(IDEMPOTENCY_ID, String.class))
        .isEqualTo(RESULT);
    verify(idempotencyRepositoryWritePort).getCompletedResult(IDEMPOTENCY_ID, String.class);
  }
}
