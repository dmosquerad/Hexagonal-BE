package com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.adapter.idempotency;

import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyRequestTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyTtlConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.port.out.configuration.IdempotencyConfigurationPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency.IdempotencySynchronousRepositoryRedisAdapterImpl;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencySynchronousRedisValueVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.idempotency.IdempotencySynchronousRedisValueVoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisIT;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisTestApplication;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.idempotency.IdempotencySynchronousRedisMapper;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.assertj.core.api.Assertions;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.BeforeEach;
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
      IdempotencySynchronousRepositoryRedisAdapterImpl.class
    })
class IdempotencySynchronousRepositoryRedisAdapterImplTestIT extends RedisIT {

  @Autowired private IdempotencySynchronousRepositoryRedisAdapterImpl adapter;
  @Autowired private IdempotencySynchronousRedisMapper mapper;
  @Autowired private StringRedisTemplate redisTemplate;
  @Autowired private ObjectMapper objectMapper;
  @MockitoBean private IdempotencyConfigurationPort configuration;

  @BeforeEach
  void setUp() {
    Mockito.when(configuration.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
  }

  @Test
  void claimsAndReadsProcessingValueWithTtl() {
    final IdempotencyRequest<String> request =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .idempotencyId(new UUID(0L, 281))
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
    final String key = mapper.toIdempotencySynchronousRedisData(request).key().getRedisKey();
    final IdempotencySynchronousRedisValueVo<String> expected =
        IdempotencySynchronousRedisValueVoTestDataBuilder.<String>builder()
            .status(IdempotencyClaimStatus.PROCESSING)
            .result(null)
            .build()
            .idempotencySynchronousRedisValueVo();

    final IdempotencyClaimStatus firstClaim = adapter.claim(request, String.class);
    final IdempotencyClaimStatus secondClaim = adapter.claim(request, String.class);
    final String stored = redisTemplate.opsForValue().get(key);
    final IdempotencySynchronousRedisValueVo<String> actual =
        objectMapper.readValue(
            stored,
            objectMapper
                .getTypeFactory()
                .constructParametricType(IdempotencySynchronousRedisValueVo.class, String.class));
    final Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);
    Assertions.assertThat(
            List.of(firstClaim, secondClaim, actual, stored.contains("test@example.com"), ttl >= 1 && ttl <= 60))
        .containsExactly(IdempotencyClaimStatus.CLAIMED, IdempotencyClaimStatus.PROCESSING, expected, false, true);
  }

  @Test
  void readsCompletedStatusWithArbitraryJsonResult() {
    final IdempotencyRequest<String> request =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .idempotencyId(new UUID(0L, 282))
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
    final String key = mapper.toIdempotencySynchronousRedisData(request).key().getRedisKey();
    redisTemplate
        .opsForValue()
        .set(
            key,
            objectMapper.writeValueAsString(
                IdempotencySynchronousRedisValueVoTestDataBuilder.<Map<String, String>>builder()
                    .status(IdempotencyClaimStatus.COMPLETED)
                    .result(Map.of("name", "Ada"))
                    .build()
                    .idempotencySynchronousRedisValueVo()));

    Assertions.assertThat(adapter.claim(request, Map.class)).isEqualTo(IdempotencyClaimStatus.COMPLETED);
  }

  @Test
  void claimsAgainAfterProcessingTtlExpires() {
    Mockito.when(configuration.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .processingTtl(Duration.ofMillis(200))
                .build()
                .idempotencyTtlConfigurationVo());
    final IdempotencyRequest<String> request =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .idempotencyId(new UUID(0L, 286))
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
    final String key = mapper.toIdempotencySynchronousRedisData(request).key().getRedisKey();

    final IdempotencyClaimStatus firstClaim = adapter.claim(request, String.class);
    Awaitility.await()
        .atMost(Duration.ofSeconds(5))
        .until(() -> Boolean.FALSE.equals(redisTemplate.hasKey(key)));
    Assertions.assertThat(List.of(firstClaim, adapter.claim(request, String.class)))
        .containsExactly(IdempotencyClaimStatus.CLAIMED, IdempotencyClaimStatus.CLAIMED);
  }

  @Test
  void concurrentClaimsHaveExactlyOneWinner() throws Exception {
    final IdempotencyRequest<String> request =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .idempotencyId(new UUID(0L, 283))
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
    final CountDownLatch start = new CountDownLatch(1);
    try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
      final var first =
          executor.submit(
              () -> {
                start.await();
                return adapter.claim(request, String.class);
              });
      final var second =
          executor.submit(
              () -> {
                start.await();
                return adapter.claim(request, String.class);
              });
      start.countDown();
      Assertions.assertThat(List.of(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS)))
          .containsExactlyInAnyOrder(
              IdempotencyClaimStatus.CLAIMED, IdempotencyClaimStatus.PROCESSING);
    }
  }

  @Test
  void differentBodiesWithSameIdHaveIndependentReservations() {
    final IdempotencyRequest<String> first =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .idempotencyId(new UUID(0L, 284))
            .body("first@example.com|Test User")
            .build()
            .idempotencyRequest();
    final IdempotencyRequest<String> second =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .idempotencyId(new UUID(0L, 284))
            .body("second@example.com|Test User")
            .build()
            .idempotencyRequest();

    Assertions.assertThat(List.of(adapter.claim(first, String.class), adapter.claim(second, String.class)))
        .containsExactly(IdempotencyClaimStatus.CLAIMED, IdempotencyClaimStatus.CLAIMED);
  }

  @Test
  void returnsErrorForInvalidStoredValues() {
    final IdempotencyRequest<String> request =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .idempotencyId(new UUID(0L, 285))
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
    final String key = mapper.toIdempotencySynchronousRedisData(request).key().getRedisKey();
    final List<IdempotencyClaimStatus> statuses =
        List.of("not-json", "{}", "{\"status\":\"UNKNOWN\"}").stream()
            .map(
                stored -> {
                  redisTemplate.opsForValue().set(key, stored);
                  return adapter.claim(request, String.class);
                })
            .toList();
    Assertions.assertThat(statuses).containsExactly(
        IdempotencyClaimStatus.ERROR, IdempotencyClaimStatus.ERROR, IdempotencyClaimStatus.ERROR);
  }

  @Test
  void completesAndRetrievesTypedResultWithCompletedTtl() {
    final IdempotencyRequest<String> request =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .idempotencyId(new UUID(0L, 287))
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
    final String key = mapper.toIdempotencySynchronousRedisData(request).key().getRedisKey();
    final TestResult result =
        new TestResult(
            UUID.fromString("00000000-0000-0000-0000-000000000001"),
            OffsetDateTime.parse("2026-01-02T03:04:05Z"),
            List.of("one", "two"));

    final IdempotencyClaimStatus firstClaim = adapter.claim(request, TestResult.class);
    adapter.complete(request, result);

    final Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);
    Assertions.assertThat(
            List.of(firstClaim, adapter.claim(request, TestResult.class),
                adapter.getCompletedResult(request, TestResult.class), ttl >= 86390 && ttl <= 86400))
        .containsExactly(IdempotencyClaimStatus.CLAIMED, IdempotencyClaimStatus.COMPLETED,
            Optional.of(result), true);
  }

  @Test
  void retrievesMapResultWithoutPolymorphicRedisDeserialization() {
    final IdempotencyRequest<String> request =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .idempotencyId(new UUID(0L, 288))
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
    adapter.claim(request, Map.class);
    adapter.complete(request, Map.of("name", "Ada"));

    Assertions.assertThat(adapter.getCompletedResult(request, Map.class).orElseThrow())
        .containsEntry("name", "Ada");
  }

  @Test
  void returnsEmptyForProcessingNullMissingMalformedAndIncompatibleResults() {
    final IdempotencyRequest<String> request =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .idempotencyId(new UUID(0L, 289))
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
    final String key = mapper.toIdempotencySynchronousRedisData(request).key().getRedisKey();

    final List<Optional<TestResult>> results = new ArrayList<>();
    results.add(adapter.getCompletedResult(request, TestResult.class));
    adapter.claim(request, TestResult.class);
    results.add(adapter.getCompletedResult(request, TestResult.class));

    for (final String stored : List.of("not-json", "{}")) {
      redisTemplate.opsForValue().set(key, stored);
      results.add(adapter.getCompletedResult(request, TestResult.class));
    }

    final IdempotencySynchronousRedisValueVo<TestResult> completedWithoutResult =
        IdempotencySynchronousRedisValueVoTestDataBuilder.<TestResult>builder()
            .status(IdempotencyClaimStatus.COMPLETED)
            .result(null)
            .build()
            .idempotencySynchronousRedisValueVo();
    redisTemplate.opsForValue().set(key, completedWithoutResult.serializeValue());
    results.add(adapter.getCompletedResult(request, TestResult.class));

    adapter.complete(request, List.of("not a result object"));
    results.add(adapter.getCompletedResult(request, TestResult.class));
    Assertions.assertThat(results).containsOnly(Optional.empty()).hasSize(6);
  }

  @Test
  void completedResultExpiresAfterCompletedTtl() {
    Mockito.when(configuration.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .completedTtl(Duration.ofSeconds(1))
                .build()
                .idempotencyTtlConfigurationVo());
    final IdempotencyRequest<String> request =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .idempotencyId(new UUID(0L, 290))
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
    final String key = mapper.toIdempotencySynchronousRedisData(request).key().getRedisKey();
    adapter.claim(request, String.class);
    adapter.complete(request, "result");

    Awaitility.await()
        .atMost(Duration.ofSeconds(5))
        .until(() -> Boolean.FALSE.equals(redisTemplate.hasKey(key)));
    Assertions.assertThat(
            List.of(adapter.getCompletedResult(request, String.class), adapter.claim(request, String.class)))
        .containsExactly(Optional.empty(), IdempotencyClaimStatus.CLAIMED);
  }

  @Test
  void releaseRemovesOnlyTheMatchingReservationAndAllowsClaimAgain() {
    final IdempotencyRequest<String> request =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .idempotencyId(new UUID(0L, 291))
            .body("first@example.com|Test User")
            .build()
            .idempotencyRequest();
    final IdempotencyRequest<String> other =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .idempotencyId(new UUID(0L, 291))
            .body("second@example.com|Test User")
            .build()
            .idempotencyRequest();
    adapter.claim(request, String.class);
    adapter.claim(other, String.class);
    adapter.complete(other, "other result");

    adapter.release(request);
    adapter.release(request);

    final IdempotencyClaimStatus claimed = adapter.claim(request, String.class);
    final Optional<String> otherResult = adapter.getCompletedResult(other, String.class);
    adapter.release(other);
    Assertions.assertThat(List.of(claimed, otherResult, adapter.getCompletedResult(other, String.class)))
        .containsExactly(IdempotencyClaimStatus.CLAIMED, Optional.of("other result"),
            Optional.empty());
  }

  record TestResult(UUID id, OffsetDateTime createdAt, List<String> values) {}
}
