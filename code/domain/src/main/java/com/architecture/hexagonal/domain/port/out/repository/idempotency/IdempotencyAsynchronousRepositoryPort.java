package com.architecture.hexagonal.domain.port.out.repository.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyResult;
import java.util.Optional;
import java.util.UUID;
import lombok.NonNull;

public interface IdempotencyAsynchronousRepositoryPort {

  Optional<IdempotencyResult<Void>> find(@NonNull UUID idempotencyId);

  boolean reserve(@NonNull UUID idempotencyId);

  void save(@NonNull UUID idempotencyId);

  void delete(@NonNull UUID idempotencyId);
}
