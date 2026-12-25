package com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.converter;

import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencySynchronousRedisValueVo;
import lombok.experimental.UtilityClass;
import org.mapstruct.Named;

@UtilityClass
public final class IdempotencyBodyFingerprintConverter {

  public static final String FINGERPRINT_BODY = "fingerprintBody";

  @Named(FINGERPRINT_BODY)
  public static String fingerprintBody(final Object body) {
    return IdempotencySynchronousRedisValueVo.fingerprintBody(body);
  }
}
