package com.architecture.hexagonal.application.service.idempotency.impl;

import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyResultTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyResultValueTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyResult;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencyAsynchronousRepositoryPort;
import java.util.Optional;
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
  void findShouldDelegateToRepository() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000001");
    final Optional<IdempotencyResult<Void>> expected =
        Optional.of(
            IdempotencyResultTestDataBuilder.<Void>builder()
                .idempotencyKey(idempotencyId)
                .value(
                    IdempotencyResultValueTestDataBuilder.<Void>builder()
                        .status(IdempotencyClaimStatus.PROCESSING)
                        .build())
                .build()
                .idempotencyResult());
    Mockito.when(idempotencyAsynchronousRepositoryPort.find(idempotencyId)).thenReturn(expected);

    Assertions.assertThat(idempotencyAsynchronousServiceImpl.find(idempotencyId))
        .isEqualTo(expected);
    Mockito.verify(idempotencyAsynchronousRepositoryPort).find(idempotencyId);
  }

  @Test
  void reserveShouldDelegateToRepository() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000001");
    Mockito.when(idempotencyAsynchronousRepositoryPort.reserve(idempotencyId)).thenReturn(true);

    Assertions.assertThat(idempotencyAsynchronousServiceImpl.reserve(idempotencyId)).isTrue();
    Mockito.verify(idempotencyAsynchronousRepositoryPort).reserve(idempotencyId);
  }

  @Test
  void saveShouldDelegateToRepository() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000001");
    idempotencyAsynchronousServiceImpl.save(idempotencyId);

    Mockito.verify(idempotencyAsynchronousRepositoryPort).save(idempotencyId);
  }

  @Test
  void deleteShouldDelegateToRepository() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000001");
    idempotencyAsynchronousServiceImpl.delete(idempotencyId);

    Mockito.verify(idempotencyAsynchronousRepositoryPort).delete(idempotencyId);
  }

  @Test
  void releaseReservationAfterFailureShouldSuppressDeleteFailure() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000001");
    final Exception actionFailure = new IllegalArgumentException();
    final IllegalStateException releaseFailure = new IllegalStateException();
    Mockito.doThrow(releaseFailure)
        .when(idempotencyAsynchronousRepositoryPort)
        .delete(idempotencyId);

    idempotencyAsynchronousServiceImpl.releaseReservationAfterFailure(idempotencyId, actionFailure);

    Assertions.assertThat(actionFailure.getSuppressed()).containsExactly(releaseFailure);
  }
}
