package com.architecture.hexagonal.domain.port.out.repository.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import java.util.UUID;
import lombok.NonNull;

public interface IdempotencyAsynchronousRepositoryPort {

  IdempotencyClaimStatus claim(@NonNull UUID idempotencyId);

  void complete(@NonNull UUID idempotencyId);

  void release(@NonNull UUID idempotencyId);
}
