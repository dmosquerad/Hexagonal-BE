package com.architecture.hexagonal.application.service.idempotency.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencyAsynchronousRepositoryPort;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IdempotencyAsynchronousServiceImplTest {

  private static final UUID IDEMPOTENCY_ID =
      UUID.fromString("00000000-0000-0000-0000-000000000001");

  @Mock private IdempotencyAsynchronousRepositoryPort idempotencyAsynchronousRepositoryPort;

  private IdempotencyAsynchronousServiceImpl idempotencyAsynchronousServiceImpl;

  @BeforeEach
  void setUp() {
    idempotencyAsynchronousServiceImpl =
        new IdempotencyAsynchronousServiceImpl(idempotencyAsynchronousRepositoryPort);
  }

  @Test
  void claimShouldDelegateToRepository() {
    when(idempotencyAsynchronousRepositoryPort.claim(IDEMPOTENCY_ID))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    assertThat(idempotencyAsynchronousServiceImpl.claim(IDEMPOTENCY_ID))
        .isEqualTo(IdempotencyClaimStatus.CLAIMED);
    verify(idempotencyAsynchronousRepositoryPort).claim(IDEMPOTENCY_ID);
  }

  @Test
  void completeShouldDelegateToRepository() {
    idempotencyAsynchronousServiceImpl.complete(IDEMPOTENCY_ID);

    verify(idempotencyAsynchronousRepositoryPort).complete(IDEMPOTENCY_ID);
  }

  @Test
  void releaseShouldDelegateToRepository() {
    idempotencyAsynchronousServiceImpl.release(IDEMPOTENCY_ID);

    verify(idempotencyAsynchronousRepositoryPort).release(IDEMPOTENCY_ID);
  }
}
