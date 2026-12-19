package com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.adapter.idempotency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyTtlConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.port.out.configuration.IdempotencyConfigurationPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency.IdempotencyAsynchronousRepositoryRedisAdapterImpl;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisIT;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisTestApplication;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.naming.RedisIdempotencyNames;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(
    classes = {RedisTestApplication.class, IdempotencyAsynchronousRepositoryRedisAdapterImpl.class})
class IdempotencyAsynchronousRepositoryRedisAdapterImplTestIT extends RedisIT {

  private static final String REQUEST_FINGERPRINT = "request-fingerprint";

  @Autowired private IdempotencyAsynchronousRepositoryRedisAdapterImpl redisAdapter;

  @Autowired private StringRedisTemplate stringRedisTemplate;

  @Autowired private RedisTemplate<String, Object> idempotencyResultRedisTemplate;

  @MockitoBean private IdempotencyConfigurationPort idempotencyConfigurationPort;

  @Test
  void claimShouldClaimNewIdempotencyKey() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000091");
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());

    assertThat(redisAdapter.claim(idempotencyId)).isEqualTo(IdempotencyClaimStatus.CLAIMED);
    assertThat(stringRedisTemplate.opsForValue().get(key(idempotencyId)))
        .isEqualTo(IdempotencyClaimStatus.PROCESSING.name());
  }

  @Test
  void claimShouldReturnExistingStatus() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000092");
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    stringRedisTemplate
        .opsForValue()
        .set(key(idempotencyId), IdempotencyClaimStatus.PROCESSING.name());

    assertThat(redisAdapter.claim(idempotencyId)).isEqualTo(IdempotencyClaimStatus.PROCESSING);
  }

  @Test
  void claimShouldRecognizeSynchronousCompletedStatus() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000093");
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    stringRedisTemplate
        .opsForValue()
        .set(key(idempotencyId), IdempotencyClaimStatus.COMPLETED.name() + ":" + REQUEST_FINGERPRINT);

    assertThat(redisAdapter.claim(idempotencyId)).isEqualTo(IdempotencyClaimStatus.COMPLETED);
  }

  @Test
  void claimShouldRejectUnknownStatus() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000094");
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    stringRedisTemplate.opsForValue().set(key(idempotencyId), "UNKNOWN");

    assertThatThrownBy(() -> redisAdapter.claim(idempotencyId))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void completeShouldDeleteOldResultAndMarkKeyCompleted() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000095");
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    idempotencyResultRedisTemplate.opsForValue().set(resultKey(idempotencyId), "stale");

    redisAdapter.complete(idempotencyId);

    assertThat(stringRedisTemplate.opsForValue().get(key(idempotencyId)))
        .isEqualTo(IdempotencyClaimStatus.COMPLETED.name());
    assertThat(idempotencyResultRedisTemplate.opsForValue().get(resultKey(idempotencyId)))
        .isNull();
  }

  @Test
  void completeShouldOverwriteLegacyStatusWithCompletedStatus() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000096");
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    stringRedisTemplate
        .opsForValue()
        .set(key(idempotencyId), IdempotencyClaimStatus.PROCESSING.name() + ":" + REQUEST_FINGERPRINT);

    redisAdapter.complete(idempotencyId);

    assertThat(stringRedisTemplate.opsForValue().get(key(idempotencyId)))
        .isEqualTo(IdempotencyClaimStatus.COMPLETED.name());
  }

  @Test
  void releaseShouldDeleteStatusAndResultKeys() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000097");
    stringRedisTemplate.opsForValue().set(key(idempotencyId), IdempotencyClaimStatus.PROCESSING.name());
    idempotencyResultRedisTemplate.opsForValue().set(resultKey(idempotencyId), "stale");

    redisAdapter.release(idempotencyId);

    assertThat(stringRedisTemplate.hasKey(key(idempotencyId))).isFalse();
    assertThat(idempotencyResultRedisTemplate.hasKey(resultKey(idempotencyId))).isFalse();
  }

  private String key(final UUID idempotencyId) {
    return RedisIdempotencyNames.KEY_PREFIX_ASYNCHRONOUS + idempotencyId;
  }

  private String resultKey(final UUID idempotencyId) {
    return key(idempotencyId) + RedisIdempotencyNames.KEY_SUFFIX_RESULT;
  }
}
