package com.architecture.hexagonal.domain.port.out.repository.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import java.util.UUID;
import lombok.NonNull;

public interface IdempotencyRepositoryWritePort {

  IdempotencyClaimStatus claim(@NonNull UUID idempotencyId);

  void complete(@NonNull UUID idempotencyId);

  <T> void complete(@NonNull UUID idempotencyId, @NonNull T result);

  <T> T getCompletedResult(@NonNull UUID idempotencyId, @NonNull Class<T> resultType);

  void release(@NonNull UUID idempotencyId);
}
