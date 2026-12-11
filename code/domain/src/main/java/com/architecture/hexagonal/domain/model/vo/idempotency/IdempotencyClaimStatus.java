package com.architecture.hexagonal.domain.model.vo.idempotency;

public enum IdempotencyClaimStatus {
  CLAIMED,
  PROCESSING,
  COMPLETED
}
