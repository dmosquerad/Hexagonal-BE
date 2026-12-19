package com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.adapter.idempotency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyRequestTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyTtlConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.port.out.configuration.IdempotencyConfigurationPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency.IdempotencySynchronousRepositoryRedisAdapterImpl;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.idempotency.IdempotencySynchronousDao.IdempotencySynchronousValueDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisIT;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisTestApplication;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.idempotency.IdempotencySynchronousRedisMapper;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(
    classes = {RedisTestApplication.class, IdempotencySynchronousRepositoryRedisAdapterImpl.class})
class IdempotencySynchronousRepositoryRedisAdapterImplTestIT extends RedisIT {

  @Autowired private IdempotencySynchronousRepositoryRedisAdapterImpl adapter;
  @Autowired private IdempotencySynchronousRedisMapper mapper;
  @Autowired private StringRedisTemplate redisTemplate;
  @Autowired private ObjectMapper objectMapper;
  @MockitoBean private IdempotencyConfigurationPort configuration;

  @BeforeEach
  void setUp() {
    when(configuration.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
  }

  @Test
  void claimsAndReadsProcessingValueWithTtl() {
    final IdempotencyRequest<String> request = request(281, "test@example.com");
    final String key = mapper.toIdempotencySynchronousDao(request).getRedisKey();

    assertThat(adapter.claim(request)).isEqualTo(IdempotencyClaimStatus.CLAIMED);
    assertThat(adapter.claim(request)).isEqualTo(IdempotencyClaimStatus.PROCESSING);
    final String stored = redisTemplate.opsForValue().get(key);
    assertThat(objectMapper.readTree(stored).get("status").asText()).isEqualTo("PROCESSING");
    assertThat(objectMapper.readTree(stored).get("result").isNull()).isTrue();
    assertThat(stored).doesNotContain("test@example.com");
    assertThat(redisTemplate.getExpire(key, TimeUnit.SECONDS)).isBetween(1L, 60L);
  }

  @Test
  void readsCompletedStatusWithArbitraryJsonResult() {
    final IdempotencyRequest<String> request = request(282, "test@example.com");
    final String key = mapper.toIdempotencySynchronousDao(request).getRedisKey();
    redisTemplate
        .opsForValue()
        .set(
            key,
            objectMapper.writeValueAsString(
                new IdempotencySynchronousValueDao<>(
                    IdempotencyClaimStatus.COMPLETED, Map.of("name", "Ada"))));

    assertThat(adapter.claim(request)).isEqualTo(IdempotencyClaimStatus.COMPLETED);
  }

  @Test
  void claimsAgainAfterProcessingTtlExpires() {
    when(configuration.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .processingTtl(Duration.ofMillis(200))
                .build()
                .idempotencyTtlConfigurationVo());
    final IdempotencyRequest<String> request = request(286, "test@example.com");
    final String key = mapper.toIdempotencySynchronousDao(request).getRedisKey();

    assertThat(adapter.claim(request)).isEqualTo(IdempotencyClaimStatus.CLAIMED);
    Awaitility.await()
        .atMost(Duration.ofSeconds(5))
        .untilAsserted(() -> assertThat(redisTemplate.hasKey(key)).isFalse());
    assertThat(adapter.claim(request)).isEqualTo(IdempotencyClaimStatus.CLAIMED);
  }

  @Test
  void concurrentClaimsHaveExactlyOneWinner() throws Exception {
    final IdempotencyRequest<String> request = request(283, "test@example.com");
    final CountDownLatch start = new CountDownLatch(1);
    try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
      final var first =
          executor.submit(
              () -> {
                start.await();
                return adapter.claim(request);
              });
      final var second =
          executor.submit(
              () -> {
                start.await();
                return adapter.claim(request);
              });
      start.countDown();
      assertThat(List.of(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS)))
          .containsExactlyInAnyOrder(
              IdempotencyClaimStatus.CLAIMED, IdempotencyClaimStatus.PROCESSING);
    }
  }

  @Test
  void differentBodiesWithSameIdHaveIndependentReservations() {
    final IdempotencyRequest<String> first = request(284, "first@example.com");
    final IdempotencyRequest<String> second = request(284, "second@example.com");

    assertThat(adapter.claim(first)).isEqualTo(IdempotencyClaimStatus.CLAIMED);
    assertThat(adapter.claim(second)).isEqualTo(IdempotencyClaimStatus.CLAIMED);
  }

  @Test
  void rejectsInvalidStoredValues() {
    final IdempotencyRequest<String> request = request(285, "test@example.com");
    final String key = mapper.toIdempotencySynchronousDao(request).getRedisKey();
    for (final String stored :
        List.of("not-json", "{}", "{\"status\":\"CLAIMED\"}", "{\"status\":\"UNKNOWN\"}")) {
      redisTemplate.opsForValue().set(key, stored);
      assertThatThrownBy(() -> adapter.claim(request)).isInstanceOf(IllegalStateException.class);
    }
  }

  @Test
  void completesAndRetrievesTypedResultWithCompletedTtl() {
    final IdempotencyRequest<String> request = request(287, "test@example.com");
    final String key = mapper.toIdempotencySynchronousDao(request).getRedisKey();
    final TestResult result =
        new TestResult(
            UUID.fromString("00000000-0000-0000-0000-000000000001"),
            OffsetDateTime.parse("2026-01-02T03:04:05Z"),
            List.of("one", "two"));

    assertThat(adapter.claim(request)).isEqualTo(IdempotencyClaimStatus.CLAIMED);
    adapter.complete(request, result);

    assertThat(adapter.claim(request)).isEqualTo(IdempotencyClaimStatus.COMPLETED);
    assertThat(adapter.getCompletedResult(request, TestResult.class)).isEqualTo(result);
    assertThat(redisTemplate.getExpire(key, TimeUnit.SECONDS)).isBetween(86390L, 86400L);
  }

  @Test
  void retrievesMapResultWithoutPolymorphicRedisDeserialization() {
    final IdempotencyRequest<String> request = request(288, "test@example.com");
    adapter.claim(request);
    adapter.complete(request, Map.of("name", "Ada"));

    assertThat(adapter.getCompletedResult(request, Map.class)).containsEntry("name", "Ada");
  }

  @Test
  void rejectsMissingProcessingMalformedAndIncompatibleResults() {
    final IdempotencyRequest<String> request = request(289, "test@example.com");
    final String key = mapper.toIdempotencySynchronousDao(request).getRedisKey();

    assertThatThrownBy(() -> adapter.getCompletedResult(request, TestResult.class))
        .isInstanceOf(IllegalStateException.class);
    adapter.claim(request);
    assertThatThrownBy(() -> adapter.getCompletedResult(request, TestResult.class))
        .isInstanceOf(IllegalStateException.class);

    for (final String stored :
        List.of("not-json", "{}", "{\"status\":\"COMPLETED\",\"result\":null}")) {
      redisTemplate.opsForValue().set(key, stored);
      assertThatThrownBy(() -> adapter.getCompletedResult(request, TestResult.class))
          .isInstanceOf(IllegalStateException.class);
    }

    adapter.complete(request, List.of("not a result object"));
    assertThatThrownBy(() -> adapter.getCompletedResult(request, TestResult.class))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void completedResultExpiresAfterCompletedTtl() {
    when(configuration.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .completedTtl(Duration.ofMillis(200))
                .build()
                .idempotencyTtlConfigurationVo());
    final IdempotencyRequest<String> request = request(290, "test@example.com");
    final String key = mapper.toIdempotencySynchronousDao(request).getRedisKey();
    adapter.claim(request);
    adapter.complete(request, "result");

    Awaitility.await()
        .atMost(Duration.ofSeconds(5))
        .untilAsserted(() -> assertThat(redisTemplate.hasKey(key)).isFalse());
    assertThatThrownBy(() -> adapter.getCompletedResult(request, String.class))
        .isInstanceOf(IllegalStateException.class);
    assertThat(adapter.claim(request)).isEqualTo(IdempotencyClaimStatus.CLAIMED);
  }

  @Test
  void releaseRemovesOnlyTheMatchingReservationAndAllowsClaimAgain() {
    final IdempotencyRequest<String> request = request(291, "first@example.com");
    final IdempotencyRequest<String> other = request(291, "second@example.com");
    adapter.claim(request);
    adapter.claim(other);
    adapter.complete(other, "other result");

    adapter.release(request);
    adapter.release(request);

    assertThat(adapter.claim(request)).isEqualTo(IdempotencyClaimStatus.CLAIMED);
    assertThat(adapter.getCompletedResult(other, String.class)).isEqualTo("other result");
    adapter.release(other);
    assertThatThrownBy(() -> adapter.getCompletedResult(other, String.class))
        .isInstanceOf(IllegalStateException.class);
  }

  private IdempotencyRequest<String> request(final int id, final String email) {
    return IdempotencyRequestTestDataBuilder.builder()
        .idempotencyId(new UUID(0L, id))
        .email(email)
        .build()
        .idempotencyRequest();
  }

  record TestResult(UUID id, OffsetDateTime createdAt, List<String> values) {}
}
