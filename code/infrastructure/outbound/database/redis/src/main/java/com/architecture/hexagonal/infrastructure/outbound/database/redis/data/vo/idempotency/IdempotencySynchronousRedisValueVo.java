package com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.message.IdempotencyRedisMessage;
import java.util.Objects;
import lombok.Builder;
import lombok.NonNull;
import org.springframework.data.redis.core.script.DigestUtils;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

@Builder
public record IdempotencySynchronousRedisValueVo<B, T>(
    @NonNull IdempotencyClaimStatus status, B body, @NonNull String bodyFingerprint, T result) {

  private static final ObjectMapper OBJECT_MAPPER =
      JsonMapper.builder().findAndAddModules().build();
  private static final String NULL_BODY_FINGERPRINT_INPUT = "\u0000";

  public static <B, T> IdempotencySynchronousRedisValueVo<B, T> of(
      final IdempotencyClaimStatus status, final B body, final T result) {
    return new IdempotencySynchronousRedisValueVo<>(status, body, fingerprintBody(body), result);
  }

  public static String fingerprintBody(final Object body) {
    return DigestUtils.sha1DigestAsHex(
        Objects.isNull(body) ? NULL_BODY_FINGERPRINT_INPUT : body.toString());
  }

  public String serializeValue() {
    try {
      return OBJECT_MAPPER.writeValueAsString(this);
    } catch (final JacksonException e) {
      throw new IllegalStateException(
          IdempotencyRedisMessage.UNABLE_TO_SERIALIZE_IDEMPOTENCY_VALUE_MESSAGE, e);
    }
  }

  public static <B, T> IdempotencySynchronousRedisValueVo<B, T> deserializeValue(
      final String stored, final Class<B> bodyType, final Class<T> resultType) {
    try {
      return OBJECT_MAPPER.readValue(
          stored,
          OBJECT_MAPPER
              .getTypeFactory()
              .constructParametricType(
                  IdempotencySynchronousRedisValueVo.class, bodyType, resultType));
    } catch (final Exception e) {
      throw new IllegalStateException(
          IdempotencyRedisMessage.UNABLE_TO_DESERIALIZE_IDEMPOTENCY_VALUE_MESSAGE, e);
    }
  }
}
