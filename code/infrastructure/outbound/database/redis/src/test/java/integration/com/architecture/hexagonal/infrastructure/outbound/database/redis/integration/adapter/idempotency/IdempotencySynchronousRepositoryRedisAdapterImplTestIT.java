package com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.adapter.idempotency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyTtlConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyRequestTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.port.out.configuration.IdempotencyConfigurationPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency.IdempotencySynchronousRepositoryRedisAdapterImpl;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisIT;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisTestApplication;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.naming.RedisIdempotencyNames;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(
    classes = {RedisTestApplication.class, IdempotencySynchronousRepositoryRedisAdapterImpl.class})
class IdempotencySynchronousRepositoryRedisAdapterImplTestIT extends RedisIT {

  @Autowired private IdempotencySynchronousRepositoryRedisAdapterImpl redisAdapter;

  @Autowired private StringRedisTemplate stringRedisTemplate;

  @Autowired private RedisTemplate<String, Object> idempotencyResultRedisTemplate;

  @MockitoBean private IdempotencyConfigurationPort idempotencyConfigurationPort;

  @Test
  void claimShouldPersistRequestSnapshotAndReturnClaimed() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000081");
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder()
            .idempotencyId(idempotencyId)
            .build()
            .idempotencyRequest();

    assertThat(redisAdapter.claim(requestSnapshot))
        .isEqualTo(IdempotencyClaimStatus.CLAIMED);
    redisAdapter.saveRequestSnapshot(requestSnapshot);
    assertThat(stringRedisTemplate.opsForValue().get(key(requestSnapshot)))
        .isEqualTo(IdempotencyClaimStatus.PROCESSING.name());
    assertThat(
            idempotencyResultRedisTemplate
                .opsForValue()
                .get(requestKey(requestSnapshot)))
        .isEqualTo(requestSnapshot);
    assertThat(
            stringRedisTemplate
                .opsForValue()
                .get(requestKey(requestSnapshot)))
        .contains("POST", "/users", "test@example.com");
    assertThat(
            idempotencyResultRedisTemplate.getExpire(
                requestKey(requestSnapshot), TimeUnit.SECONDS))
        .isBetween(1L, TimeUnit.HOURS.toSeconds(24));
  }

  @Test
  void claimShouldReturnProcessingForMatchingRequest() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000082");
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder()
            .idempotencyId(idempotencyId)
            .build()
            .idempotencyRequest();
    stringRedisTemplate
        .opsForValue()
        .set(key(requestSnapshot), IdempotencyClaimStatus.PROCESSING.name());

    assertThat(redisAdapter.claim(requestSnapshot))
        .isEqualTo(IdempotencyClaimStatus.PROCESSING);
  }

  @Test
  void claimShouldReplayMatchingLegacyEntry() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000083");
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder()
            .idempotencyId(idempotencyId)
            .build()
            .idempotencyRequest();
    final String legacyKey = RedisIdempotencyNames.KEY_PREFIX_ASYNCHRONOUS + idempotencyId;
    stringRedisTemplate
        .opsForValue()
        .set(
            legacyKey,
            IdempotencyClaimStatus.COMPLETED.name() + ":" + requestSnapshot.fingerprint());
    idempotencyResultRedisTemplate
        .opsForValue()
        .set(legacyKey + RedisIdempotencyNames.KEY_SUFFIX_RESULT, "legacy-result");

    assertThat(redisAdapter.claim(requestSnapshot))
        .isEqualTo(IdempotencyClaimStatus.COMPLETED);
    assertThat(redisAdapter.getCompletedResult(requestSnapshot, String.class))
        .isEqualTo("legacy-result");
  }

  @Test
  void claimShouldStoreDistinctRequestsUnderCompositeKeys() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000084");
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder()
            .idempotencyId(idempotencyId)
            .build()
            .idempotencyRequest();
    final IdempotencyRequest otherRequestSnapshot =
        IdempotencyRequestTestDataBuilder.builder()
            .idempotencyId(idempotencyId)
            .email("other@example.com")
            .build()
            .idempotencyRequest();
    assertThat(redisAdapter.claim(requestSnapshot))
        .isEqualTo(IdempotencyClaimStatus.CLAIMED);
    redisAdapter.saveRequestSnapshot(requestSnapshot);
    redisAdapter.complete(requestSnapshot, "first-result");

    assertThat(redisAdapter.claim(otherRequestSnapshot))
        .isEqualTo(IdempotencyClaimStatus.CLAIMED);
    redisAdapter.saveRequestSnapshot(otherRequestSnapshot);
    assertThat(stringRedisTemplate.opsForValue().get(key(requestSnapshot)))
        .isEqualTo(IdempotencyClaimStatus.COMPLETED.name());
    assertThat(
            idempotencyResultRedisTemplate
                .opsForValue()
                .get(resultKey(requestSnapshot)))
        .isEqualTo("first-result");
    assertThat(stringRedisTemplate.opsForValue().get(key(otherRequestSnapshot)))
        .isEqualTo(IdempotencyClaimStatus.PROCESSING.name());
    assertThat(
            idempotencyResultRedisTemplate
                .opsForValue()
                .get(requestKey(requestSnapshot)))
        .isEqualTo(requestSnapshot);
    assertThat(
            idempotencyResultRedisTemplate
                .opsForValue()
                .get(requestKey(otherRequestSnapshot)))
        .isEqualTo(otherRequestSnapshot);

    redisAdapter.complete(otherRequestSnapshot, "second-result");

    assertThat(redisAdapter.claim(requestSnapshot))
        .isEqualTo(IdempotencyClaimStatus.COMPLETED);
    assertThat(redisAdapter.claim(otherRequestSnapshot))
        .isEqualTo(IdempotencyClaimStatus.COMPLETED);
    assertThat(
            redisAdapter.getCompletedResult(requestSnapshot, String.class))
        .isEqualTo("first-result");
    assertThat(
            redisAdapter.getCompletedResult(otherRequestSnapshot, String.class))
        .isEqualTo("second-result");
  }

  @Test
  void claimShouldRejectUnknownStatus() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000085");
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder()
            .idempotencyId(idempotencyId)
            .build()
            .idempotencyRequest();
    stringRedisTemplate.opsForValue().set(key(requestSnapshot), "UNKNOWN");

    assertThatThrownBy(() -> redisAdapter.claim(requestSnapshot))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void completeShouldStoreAndReturnResult() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000086");
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder()
            .idempotencyId(idempotencyId)
            .build()
            .idempotencyRequest();
    final String result = "stored-result";

    redisAdapter.claim(requestSnapshot);
    redisAdapter.complete(requestSnapshot, result);

    assertThat(redisAdapter.getCompletedResult(requestSnapshot, String.class))
        .isEqualTo(result);
    assertThat(stringRedisTemplate.opsForValue().get(key(requestSnapshot)))
        .isEqualTo(IdempotencyClaimStatus.COMPLETED.name());
  }

  @Test
  void getCompletedResultShouldFailWhenNoResultWasStored() {
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder()
            .idempotencyId(UUID.fromString("00000000-0000-0000-0000-000000000087"))
            .build()
            .idempotencyRequest();
    assertThatThrownBy(
            () -> redisAdapter.getCompletedResult(requestSnapshot, String.class))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void releaseShouldDeleteStatusAndResultKeys() {
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000088");
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    final IdempotencyRequest requestSnapshot =
        IdempotencyRequestTestDataBuilder.builder()
            .idempotencyId(idempotencyId)
            .build()
            .idempotencyRequest();
    redisAdapter.claim(requestSnapshot);
    redisAdapter.saveRequestSnapshot(requestSnapshot);
    redisAdapter.complete(requestSnapshot, "stored-result");

    redisAdapter.release(requestSnapshot);

    assertThat(stringRedisTemplate.hasKey(key(requestSnapshot))).isFalse();
    assertThat(
            idempotencyResultRedisTemplate.hasKey(resultKey(requestSnapshot)))
        .isFalse();
    assertThat(
            idempotencyResultRedisTemplate.hasKey(requestKey(requestSnapshot)))
        .isFalse();
  }

  private String key(final IdempotencyRequest requestSnapshot) {
    return RedisIdempotencyNames.KEY_PREFIX_SYNCHRONOUS
        + requestSnapshot.idempotencyId()
        + ":"
        + requestSnapshot.fingerprint();
  }

  private String resultKey(final IdempotencyRequest requestSnapshot) {
    return key(requestSnapshot) + RedisIdempotencyNames.KEY_SUFFIX_RESULT;
  }

  private String requestKey(final IdempotencyRequest requestSnapshot) {
    return key(requestSnapshot) + RedisIdempotencyNames.KEY_SUFFIX_REQUEST;
  }
}
