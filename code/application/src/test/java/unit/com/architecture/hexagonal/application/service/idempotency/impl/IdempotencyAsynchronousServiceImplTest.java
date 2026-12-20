package com.architecture.hexagonal.application.service.idempotency.impl;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencyAsynchronousRepositoryPort;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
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
    Mockito.when(idempotencyAsynchronousRepositoryPort.claim(idempotencyId))
        .thenReturn(IdempotencyClaimStatus.CLAIMED);

    Assertions.assertThat(idempotencyAsynchronousServiceImpl.claim(idempotencyId))
        .isEqualTo(IdempotencyClaimStatus.CLAIMED);
    Mockito.verify(idempotencyAsynchronousRepositoryPort).claim(idempotencyId);
  }

  @Test
  void completeShouldDelegateToRepository() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000001");
    idempotencyAsynchronousServiceImpl.complete(idempotencyId);

    Mockito.verify(idempotencyAsynchronousRepositoryPort).complete(idempotencyId);
  }

  @Test
  void releaseShouldDelegateToRepository() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000001");
    idempotencyAsynchronousServiceImpl.release(idempotencyId);

    Mockito.verify(idempotencyAsynchronousRepositoryPort).release(idempotencyId);
  }
}
