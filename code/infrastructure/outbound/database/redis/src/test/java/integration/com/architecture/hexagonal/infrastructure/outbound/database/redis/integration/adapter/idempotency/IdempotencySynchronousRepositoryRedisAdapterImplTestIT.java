package com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.adapter.idempotency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyRequestTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyTtlConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.exception.IdempotencyRequestConflictException;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyTtlConfigurationVo;
import com.architecture.hexagonal.domain.port.out.configuration.IdempotencyConfigurationPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency.IdempotencySynchronousRepositoryRedisAdapterImpl;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisIT;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisTestApplication;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.naming.RedisIdempotencyNames;
import java.util.Map;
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
  void claimShouldStoreRequestFieldsIndependentlyAndReturnClaimed() {
    final IdempotencyRequest<String> request = request(81, "test@example.com");
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(ttlConfiguration());

    assertThat(redisAdapter.claim(request)).isEqualTo(IdempotencyClaimStatus.CLAIMED);

    assertThat(stringRedisTemplate.opsForValue().get(statusKey(request)))
        .isEqualTo(IdempotencyClaimStatus.PROCESSING.name());
    assertThat(stringRedisTemplate.opsForHash().entries(requestKey(request)))
        .containsAllEntriesOf(
            Map.of(
                "idempotencyId", request.idempotencyId().toString(),
                "method", request.method(),
                "path", request.path(),
                "body", "\"test@example.com|Test User\""));
    assertThat(stringRedisTemplate.getExpire(requestKey(request), TimeUnit.SECONDS))
        .isBetween(1L, TimeUnit.MINUTES.toSeconds(2));
  }

  @Test
  void claimShouldReturnProcessingForMatchingRequestAndConflictForDifferentRequest() {
    final IdempotencyRequest<String> request = request(82, "test@example.com");
    final IdempotencyRequest<String> differentRequest = request(82, "other@example.com");
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(ttlConfiguration());

    assertThat(redisAdapter.claim(request)).isEqualTo(IdempotencyClaimStatus.CLAIMED);
    assertThat(redisAdapter.claim(request)).isEqualTo(IdempotencyClaimStatus.PROCESSING);
    assertThatThrownBy(() -> redisAdapter.claim(differentRequest))
        .isInstanceOf(IdempotencyRequestConflictException.class);
  }

  @Test
  void completedRequestShouldReplayResultOnlyForMatchingRequest() {
    final IdempotencyRequest<String> request = request(83, "test@example.com");
    final IdempotencyRequest<String> differentRequest = request(83, "other@example.com");
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(ttlConfiguration());

    assertThat(redisAdapter.claim(request)).isEqualTo(IdempotencyClaimStatus.CLAIMED);
    redisAdapter.complete(request, "completed-result");

    assertThat(redisAdapter.claim(request)).isEqualTo(IdempotencyClaimStatus.COMPLETED);
    assertThat(redisAdapter.getCompletedResult(request, String.class))
        .isEqualTo("completed-result");
    assertThatThrownBy(() -> redisAdapter.getCompletedResult(differentRequest, String.class))
        .isInstanceOf(IdempotencyRequestConflictException.class);
  }

  @Test
  void releaseShouldDeleteStatusRequestFieldsAndResult() {
    final IdempotencyRequest<String> request = request(84, "test@example.com");
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(ttlConfiguration());

    redisAdapter.claim(request);
    redisAdapter.complete(request, "completed-result");
    redisAdapter.release(request);

    assertThat(stringRedisTemplate.hasKey(statusKey(request))).isFalse();
    assertThat(stringRedisTemplate.hasKey(requestKey(request))).isFalse();
    assertThat(idempotencyResultRedisTemplate.hasKey(resultKey(request))).isFalse();
  }

  private IdempotencyRequest<String> request(final int id, final String email) {
    return IdempotencyRequestTestDataBuilder.builder()
        .idempotencyId(new UUID(0L, id))
        .email(email)
        .build()
        .idempotencyRequest();
  }

  private IdempotencyTtlConfigurationVo ttlConfiguration() {
    return IdempotencyTtlConfigurationVoTestDataBuilder.builder()
        .build()
        .idempotencyTtlConfigurationVo();
  }

  private String statusKey(final IdempotencyRequest<?> request) {
    return RedisIdempotencyNames.KEY_PREFIX_SYNCHRONOUS + request.idempotencyId();
  }

  private String requestKey(final IdempotencyRequest<?> request) {
    return statusKey(request) + RedisIdempotencyNames.KEY_SUFFIX_REQUEST;
  }

  private String resultKey(final IdempotencyRequest<?> request) {
    return statusKey(request) + RedisIdempotencyNames.KEY_SUFFIX_RESULT;
  }
}
