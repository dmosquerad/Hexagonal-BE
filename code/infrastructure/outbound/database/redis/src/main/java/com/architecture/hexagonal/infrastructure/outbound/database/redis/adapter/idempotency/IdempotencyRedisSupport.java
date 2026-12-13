package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.naming.RedisIdempotencyNames;
import java.time.Duration;
import java.util.UUID;

final class IdempotencyRedisSupport {

  static final String CLAIM_RESULT_MISSING_MESSAGE =
      "Redis did not return an idempotency claim result";
  static final String UNKNOWN_IDEMPOTENCY_STATUS_MESSAGE =
      "Redis contains an unknown idempotency status";
  static final String COMPLETED_RESULT_MISSING_MESSAGE =
      "Redis does not contain a completed idempotency result";
  static final Duration PROCESSING_TTL = Duration.ofSeconds(60);
  static final Duration COMPLETED_TTL = Duration.ofHours(24);
  private static final String STATUS_SEPARATOR = ":";

  private IdempotencyRedisSupport() {}

  static String key(final UUID idempotencyId) {
    return RedisIdempotencyNames.KEY_PREFIX_ASYNCHRONOUS + idempotencyId;
  }

  static String resultKey(final UUID idempotencyId) {
    return key(idempotencyId) + RedisIdempotencyNames.KEY_SUFFIX_RESULT;
  }

  static String synchronousKey(final UUID idempotencyId, final String requestFingerprint) {
    return RedisIdempotencyNames.KEY_PREFIX_SYNCHRONOUS
        + idempotencyId
        + STATUS_SEPARATOR
        + requestFingerprint;
  }

  static String synchronousResultKey(final UUID idempotencyId, final String requestFingerprint) {
    return synchronousKey(idempotencyId, requestFingerprint)
        + RedisIdempotencyNames.KEY_SUFFIX_RESULT;
  }

  static String synchronousRequestKey(final UUID idempotencyId, final String requestFingerprint) {
    return synchronousKey(idempotencyId, requestFingerprint)
        + RedisIdempotencyNames.KEY_SUFFIX_REQUEST;
  }

  static StoredStatus parseStatus(final String storedValue) {
    final int separatorIndex = storedValue.indexOf(STATUS_SEPARATOR);
    final String statusValue =
        separatorIndex < 0 ? storedValue : storedValue.substring(0, separatorIndex);
    try {
      final IdempotencyClaimStatus status = IdempotencyClaimStatus.valueOf(statusValue);
      if (status != IdempotencyClaimStatus.PROCESSING
          && status != IdempotencyClaimStatus.COMPLETED) {
        throw new IllegalArgumentException();
      }
      final String fingerprint =
          separatorIndex < 0 ? null : storedValue.substring(separatorIndex + 1);
      return new StoredStatus(status, fingerprint);
    } catch (final IllegalArgumentException failure) {
      throw new IllegalStateException(UNKNOWN_IDEMPOTENCY_STATUS_MESSAGE, failure);
    }
  }

  record StoredStatus(IdempotencyClaimStatus status, String requestFingerprint) {}
}
