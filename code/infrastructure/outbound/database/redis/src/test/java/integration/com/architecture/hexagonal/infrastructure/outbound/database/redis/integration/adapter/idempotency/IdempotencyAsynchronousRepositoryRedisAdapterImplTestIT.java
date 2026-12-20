package com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.adapter.idempotency;

import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyTtlConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.port.out.configuration.IdempotencyConfigurationPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency.IdempotencyAsynchronousRepositoryRedisAdapterImpl;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.idempotency.IdempotencyAsynchronousRedisData;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencyAsynchronousRedisValueVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.dao.idempotency.IdempotencyAsynchronousRedisDataTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.idempotency.IdempotencyAsynchronousRedisKeyVoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.idempotency.IdempotencyAsynchronousRedisValueVoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisIT;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisTestApplication;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.naming.RedisIdempotencyNames;
import java.util.List;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(
    classes = {
      RedisTestApplication.class,
      IdempotencyAsynchronousRepositoryRedisAdapterImpl.class
    })
class IdempotencyAsynchronousRepositoryRedisAdapterImplTestIT extends RedisIT {

  private static final String REQUEST_FINGERPRINT = "request-fingerprint";

  @Autowired private IdempotencyAsynchronousRepositoryRedisAdapterImpl redisAdapter;

  @Autowired private StringRedisTemplate stringRedisTemplate;

  @Autowired private ObjectMapper objectMapper;

  @MockitoBean private IdempotencyConfigurationPort idempotencyConfigurationPort;

  @Test
  void claimShouldClaimNewIdempotencyKey() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000091");
    final String key = RedisIdempotencyNames.KEY_PREFIX_ASYNCHRONOUS + idempotencyId;
    final IdempotencyAsynchronousRedisData expected =
        IdempotencyAsynchronousRedisDataTestDataBuilder.builder()
            .key(
                IdempotencyAsynchronousRedisKeyVoTestDataBuilder.builder()
                    .idempotencyId(idempotencyId)
                    .build()
                    .idempotencyAsynchronousRedisKeyVo())
            .value(
                IdempotencyAsynchronousRedisValueVoTestDataBuilder.builder()
                    .status(IdempotencyClaimStatus.PROCESSING)
                    .build()
                    .idempotencyAsynchronousRedisValueVo())
            .build()
            .idempotencyAsynchronousRedisData();
    Mockito.when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());

    final IdempotencyClaimStatus firstClaim = redisAdapter.claim(idempotencyId);
    final IdempotencyAsynchronousRedisValueVo actual =
        objectMapper.readValue(
            stringRedisTemplate.opsForValue().get(key),
            IdempotencyAsynchronousRedisValueVo.class);
    Assertions.assertThat(List.of(firstClaim, actual, redisAdapter.claim(idempotencyId)))
        .containsExactly(IdempotencyClaimStatus.CLAIMED, expected.value(), IdempotencyClaimStatus.PROCESSING);
  }

  @Test
  void claimShouldReturnErrorForLegacyPlainStatus() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000092");
    final String key = RedisIdempotencyNames.KEY_PREFIX_ASYNCHRONOUS + idempotencyId;
    Mockito.when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    stringRedisTemplate
        .opsForValue()
        .set(key, IdempotencyClaimStatus.PROCESSING.name());

    Assertions.assertThat(redisAdapter.claim(idempotencyId)).isEqualTo(IdempotencyClaimStatus.ERROR);
  }

  @Test
  void claimShouldReturnErrorForLegacyStatusWithFingerprint() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000093");
    final String key = RedisIdempotencyNames.KEY_PREFIX_ASYNCHRONOUS + idempotencyId;
    Mockito.when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    stringRedisTemplate
        .opsForValue()
        .set(key, IdempotencyClaimStatus.COMPLETED.name() + ":" + REQUEST_FINGERPRINT);

    Assertions.assertThat(redisAdapter.claim(idempotencyId)).isEqualTo(IdempotencyClaimStatus.ERROR);
  }

  @Test
  void claimShouldReturnErrorForUnknownStatus() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000094");
    final String key = RedisIdempotencyNames.KEY_PREFIX_ASYNCHRONOUS + idempotencyId;
    Mockito.when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    stringRedisTemplate.opsForValue().set(key, "UNKNOWN");

    Assertions.assertThat(redisAdapter.claim(idempotencyId)).isEqualTo(IdempotencyClaimStatus.ERROR);
  }

  @Test
  void completeShouldMarkStatusAndKeepSeparateResult() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000095");
    final String key = RedisIdempotencyNames.KEY_PREFIX_ASYNCHRONOUS + idempotencyId;
    final String resultKey = key + RedisIdempotencyNames.KEY_SUFFIX_RESULT;
    final IdempotencyAsynchronousRedisData expected =
        IdempotencyAsynchronousRedisDataTestDataBuilder.builder()
            .key(
                IdempotencyAsynchronousRedisKeyVoTestDataBuilder.builder()
                    .idempotencyId(idempotencyId)
                    .build()
                    .idempotencyAsynchronousRedisKeyVo())
            .value(
                IdempotencyAsynchronousRedisValueVoTestDataBuilder.builder()
                    .status(IdempotencyClaimStatus.COMPLETED)
                    .build()
                    .idempotencyAsynchronousRedisValueVo())
            .build()
            .idempotencyAsynchronousRedisData();
    Mockito.when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    stringRedisTemplate.opsForValue().set(resultKey, "stale");

    redisAdapter.complete(idempotencyId);

    final IdempotencyAsynchronousRedisValueVo actual =
        objectMapper.readValue(
            stringRedisTemplate.opsForValue().get(key),
            IdempotencyAsynchronousRedisValueVo.class);
    Assertions.assertThat(
            List.of(
                actual,
                redisAdapter.claim(idempotencyId),
                stringRedisTemplate.opsForValue().get(resultKey)))
        .containsExactly(expected.value(), IdempotencyClaimStatus.COMPLETED, "stale");
  }

  @Test
  void completeShouldOverwriteLegacyStatusWithCompletedStatus() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000096");
    final String key = RedisIdempotencyNames.KEY_PREFIX_ASYNCHRONOUS + idempotencyId;
    final IdempotencyAsynchronousRedisData expected =
        IdempotencyAsynchronousRedisDataTestDataBuilder.builder()
            .key(
                IdempotencyAsynchronousRedisKeyVoTestDataBuilder.builder()
                    .idempotencyId(idempotencyId)
                    .build()
                    .idempotencyAsynchronousRedisKeyVo())
            .value(
                IdempotencyAsynchronousRedisValueVoTestDataBuilder.builder()
                    .status(IdempotencyClaimStatus.COMPLETED)
                    .build()
                    .idempotencyAsynchronousRedisValueVo())
            .build()
            .idempotencyAsynchronousRedisData();
    Mockito.when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    stringRedisTemplate
        .opsForValue()
        .set(key, IdempotencyClaimStatus.PROCESSING.name() + ":" + REQUEST_FINGERPRINT);

    redisAdapter.complete(idempotencyId);

    final IdempotencyAsynchronousRedisValueVo actual =
        objectMapper.readValue(
            stringRedisTemplate.opsForValue().get(key),
            IdempotencyAsynchronousRedisValueVo.class);
    Assertions.assertThat(actual).isEqualTo(expected.value());
  }

  @Test
  void releaseShouldDeleteStatusKeyAndKeepResultKey() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000097");
    final String key = RedisIdempotencyNames.KEY_PREFIX_ASYNCHRONOUS + idempotencyId;
    final String resultKey = key + RedisIdempotencyNames.KEY_SUFFIX_RESULT;
    stringRedisTemplate.opsForValue().set(key, IdempotencyClaimStatus.PROCESSING.name());
    stringRedisTemplate.opsForValue().set(resultKey, "stale");

    redisAdapter.release(idempotencyId);

    Assertions.assertThat(
            List.of(
                stringRedisTemplate.hasKey(key),
                stringRedisTemplate.opsForValue().get(resultKey)))
        .containsExactly(false, "stale");
  }

}
