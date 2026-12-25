package com.architecture.hexagonal.domain.model.vo.idempotency;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

public enum IdempotencyClaimStatus {
  CLAIMED,
  PROCESSING,
  COMPLETED,
  REQUEST_MISMATCH;

  @NoArgsConstructor(access = AccessLevel.PRIVATE)
  public static final class Naming {
    public static final String CLAIMED = "CLAIMED";
    public static final String PROCESSING = "PROCESSING";
    public static final String COMPLETED = "COMPLETED";
    public static final String REQUEST_MISMATCH = "REQUEST_MISMATCH";
  }
}
