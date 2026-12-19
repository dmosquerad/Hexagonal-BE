package com.architecture.hexagonal.domain.model.vo.idempotency;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

public enum IdempotencyClaimStatus {
  CLAIMED,
  PROCESSING,
  COMPLETED;

  @NoArgsConstructor(access = AccessLevel.PRIVATE)
  public static final class Naming {
    public static final String PROCESSING = "PROCESSING";
  }
}
