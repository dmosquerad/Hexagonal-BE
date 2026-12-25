package com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.adapter.idempotency;

import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyTtlConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyResult;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyResultValue;
import com.architecture.hexagonal.domain.port.out.configuration.IdempotencyConfigurationPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency.IdempotencyAsynchronousRepositoryRedisAdapterImpl;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.idempotency.IdempotencyAsynchronousRedisData;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencyAsynchronousRedisValueVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.dao.idempotency.IdempotencyAsynchronousRedisDataTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.idempotency.IdempotencyAsynchronousRedisKeyVoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.idempotency.IdempotencyAsynchronousRedisValueVoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisIT;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisTestApplication;
import java.util.List;
import java.util.Optional;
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
  void reserveShouldClaimNewIdempotencyKey() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000091");
    final String key = idempotencyId.toString();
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

    final boolean firstReservation = redisAdapter.reserve(idempotencyId);
    final IdempotencyAsynchronousRedisValueVo actual =
        objectMapper.readValue(
            stringRedisTemplate.opsForValue().get(key),
            IdempotencyAsynchronousRedisValueVo.class);
    final boolean secondReservation = redisAdapter.reserve(idempotencyId);
    Assertions.assertThat(
            List.of(
                firstReservation,
                actual,
                secondReservation,
                redisAdapter.find(idempotencyId)))
        .containsExactly(
            true,
            expected.value(),
            false,
            Optional.of(
                IdempotencyResult.<Void>builder()
                    .idempotencyKey(idempotencyId)
                    .value(
                        IdempotencyResultValue.<Void>builder()
                            .status(IdempotencyClaimStatus.PROCESSING)
                            .result(Optional.empty())
                            .build())
                    .build()));
  }

  @Test
  void findShouldTreatLegacyPlainStatusAsAbsent() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000092");
    final String key = idempotencyId.toString();
    stringRedisTemplate
        .opsForValue()
        .set(key, IdempotencyClaimStatus.PROCESSING.name());

    Assertions.assertThat(redisAdapter.find(idempotencyId)).isEmpty();
  }

  @Test
  void findShouldTreatLegacyStatusWithFingerprintAsAbsent() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000093");
    final String key = idempotencyId.toString();
    stringRedisTemplate
        .opsForValue()
        .set(key, IdempotencyClaimStatus.COMPLETED.name() + ":" + REQUEST_FINGERPRINT);

    Assertions.assertThat(redisAdapter.find(idempotencyId)).isEmpty();
  }

  @Test
  void findShouldTreatUnknownStatusAsAbsent() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000094");
    final String key = idempotencyId.toString();
    stringRedisTemplate.opsForValue().set(key, "UNKNOWN");

    Assertions.assertThat(redisAdapter.find(idempotencyId)).isEmpty();
  }

  @Test
  void saveShouldMarkStatusAndKeepOtherKey() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000095");
    final String key = idempotencyId.toString();
    final String otherKey = key + ":other";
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
    stringRedisTemplate.opsForValue().set(otherKey, "unchanged");

    redisAdapter.save(idempotencyId);

    final IdempotencyAsynchronousRedisValueVo actual =
        objectMapper.readValue(
            stringRedisTemplate.opsForValue().get(key),
            IdempotencyAsynchronousRedisValueVo.class);
    Assertions.assertThat(
            List.of(
                actual,
                redisAdapter.find(idempotencyId).orElseThrow().value().status(),
                stringRedisTemplate.opsForValue().get(otherKey)))
        .containsExactly(expected.value(), IdempotencyClaimStatus.COMPLETED, "unchanged");
  }

  @Test
  void saveShouldOverwriteLegacyStatusWithCompletedStatus() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000096");
    final String key = idempotencyId.toString();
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

    redisAdapter.save(idempotencyId);

    final IdempotencyAsynchronousRedisValueVo actual =
        objectMapper.readValue(
            stringRedisTemplate.opsForValue().get(key),
            IdempotencyAsynchronousRedisValueVo.class);
    Assertions.assertThat(actual).isEqualTo(expected.value());
  }

  @Test
  void deleteShouldDeleteStatusKeyAndKeepOtherKey() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000097");
    final String key = idempotencyId.toString();
    final String otherKey = key + ":other";
    stringRedisTemplate.opsForValue().set(key, IdempotencyClaimStatus.PROCESSING.name());
    stringRedisTemplate.opsForValue().set(otherKey, "unchanged");

    redisAdapter.delete(idempotencyId);

    Assertions.assertThat(
            List.of(
                stringRedisTemplate.hasKey(key),
                stringRedisTemplate.opsForValue().get(otherKey)))
        .containsExactly(false, "unchanged");
  }

}
