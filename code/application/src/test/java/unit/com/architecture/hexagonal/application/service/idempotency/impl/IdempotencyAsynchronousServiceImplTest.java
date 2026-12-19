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

  @Mock private IdempotencyAsynchronousRepositoryPort idempotencyAsynchronousRepositoryPort;

  private IdempotencyAsynchronousServiceImpl idempotencyAsynchronousServiceImpl;

  @BeforeEach
  void setUp() {
    idempotencyAsynchronousServiceImpl =
        new IdempotencyAsynchronousServiceImpl(idempotencyAsynchronousRepositoryPort);
  }

  @Test
  void claimShouldDelegateToRepository() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000001");
    when(idempotencyAsynchronousRepositoryPort.claim(idempotencyId))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    assertThat(idempotencyAsynchronousServiceImpl.claim(idempotencyId))
        .isEqualTo(IdempotencyClaimStatus.CLAIMED);
    verify(idempotencyAsynchronousRepositoryPort).claim(idempotencyId);
  }

  @Test
  void completeShouldDelegateToRepository() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000001");
    idempotencyAsynchronousServiceImpl.complete(idempotencyId);

    verify(idempotencyAsynchronousRepositoryPort).complete(idempotencyId);
  }

  @Test
  void releaseShouldDelegateToRepository() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000001");
    idempotencyAsynchronousServiceImpl.release(idempotencyId);

    verify(idempotencyAsynchronousRepositoryPort).release(idempotencyId);
  }
}
