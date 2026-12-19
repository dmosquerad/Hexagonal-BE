package com.architecture.hexagonal.infrastructure.outbound.database.redis.data.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.naming.RedisIdempotencyNames;
import java.io.Serial;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;
import lombok.Builder;
import lombok.NonNull;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Builder
public record IdempotencySynchronousDao<B, T>(
    @NonNull IdempotencySynchronousDao.IdempotencySynchronousKeyDao<B> key,
    IdempotencySynchronousDao.IdempotencySynchronousValueDao<T> value)
    implements Serializable {

  @Serial private static final long serialVersionUID = 1L;

  public record IdempotencySynchronousKeyDao<B>(
      @NonNull UUID idempotencyId, @NonNull String method, @NonNull String path, B body) {}

  @Builder
  public record IdempotencySynchronousValueDao<T>(@NonNull IdempotencyClaimStatus status, T result) {}

  public String serializeValue() {
    try {
      return new ObjectMapper().writeValueAsString(value);
    } catch (final JacksonException failure) {
      throw new IllegalStateException("Could not serialize idempotency value", failure);
    }
  }

  public static <T> IdempotencySynchronousValueDao<T> deserializeValue(
      final String stored, final Class<T> resultType) {
    final ObjectMapper objectMapper = new ObjectMapper();
    return objectMapper.readValue(
        stored,
        objectMapper
            .getTypeFactory()
            .constructParametricType(IdempotencySynchronousValueDao.class, resultType));
  }

  public String getRedisKey() {
    return RedisIdempotencyNames.KEY_PREFIX_SYNCHRONOUS
        + key.idempotencyId()
        + ":"
        + key.method()
        + ":"
        + key.path()
        + ":"
        + hashBody(key.body());
  }

  public static <B> String hashBody(final B body) {
    try {
      return HexFormat.of()
          .formatHex(
              MessageDigest.getInstance("SHA-256")
                  .digest(body.toString().getBytes(StandardCharsets.UTF_8)));
    } catch (final NoSuchAlgorithmException failure) {
      throw new IllegalStateException("SHA-256 is not available", failure);
    }
  }
}
