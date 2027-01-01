package com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.adapter.idempotency;

import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyRequestTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyTtlConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyResult;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyResultValue;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.port.out.configuration.IdempotencyConfigurationPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency.IdempotencyAsynchronousRepositoryRedisAdapterImpl;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency.IdempotencySynchronousRepositoryRedisAdapterImpl;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencySynchronousRedisValueVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.idempotency.IdempotencySynchronousRedisValueVoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisIT;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisTestApplication;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.idempotency.IdempotencyAsynchronousRedisMapper;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.idempotency.IdempotencySynchronousRedisMapper;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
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
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(
    classes = {
      RedisTestApplication.class,
      IdempotencySynchronousRepositoryRedisAdapterImpl.class
    })
class IdempotencySynchronousRepositoryRedisAdapterImplTestIT extends RedisIT {

  @Autowired private IdempotencySynchronousRepositoryRedisAdapterImpl adapter;
  @MockitoSpyBean private IdempotencySynchronousRedisMapper mapper;
  @MockitoSpyBean private IdempotencyAsynchronousRedisMapper asynchronousMapper;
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
    final IdempotencySynchronousRedisValueVo<Object, String> expected =
        IdempotencySynchronousRedisValueVoTestDataBuilder.<String>builder()
            .status(IdempotencyClaimStatus.PROCESSING)
            .result(null)
            .build()
            .idempotencySynchronousRedisValueVo();

    final IdempotencyClaimStatus firstClaim = statusAfterReserve(request, String.class);
    final IdempotencyClaimStatus secondClaim = statusAfterReserve(request, String.class);
    final String stored = redisTemplate.opsForValue().get(key);
    final IdempotencySynchronousRedisValueVo<Object, String> actual =
        objectMapper.readValue(
            stored,
            objectMapper
                .getTypeFactory()
                .constructParametricType(IdempotencySynchronousRedisValueVo.class, Object.class, String.class));
    final Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);
    Assertions.assertThat(
            List.of(firstClaim, secondClaim, actual, stored.contains("test@example.com"), ttl >= 1 && ttl <= 60))
        .containsExactly(IdempotencyClaimStatus.CLAIMED, IdempotencyClaimStatus.PROCESSING, expected, true, true);
    Mockito.verify(mapper, Mockito.times(2)).toIdempotencySynchronousProcessingRedisData(request);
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

    Assertions.assertThat(statusAfterReserve(request, Map.class)).isEqualTo(IdempotencyClaimStatus.COMPLETED);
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

    final IdempotencyClaimStatus firstClaim = statusAfterReserve(request, String.class);
    Awaitility.await()
        .atMost(Duration.ofSeconds(5))
        .until(() -> Boolean.FALSE.equals(redisTemplate.hasKey(key)));
    Assertions.assertThat(List.of(firstClaim, statusAfterReserve(request, String.class)))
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
    try (final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
      final Future<IdempotencyClaimStatus> first =
          executor.submit(
              () -> {
                start.await();
                return statusAfterReserve(request, String.class);
              });
      final Future<IdempotencyClaimStatus> second =
          executor.submit(
              () -> {
                start.await();
                return statusAfterReserve(request, String.class);
              });
      start.countDown();
      Assertions.assertThat(List.of(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS)))
          .containsExactlyInAnyOrder(
              IdempotencyClaimStatus.CLAIMED, IdempotencyClaimStatus.PROCESSING);
    }
  }

  @Test
  void synchronousAndAsynchronousRequestsWithSameIdHaveIndependentKeys() {
    final UUID id = new UUID(0L, 295);
    final IdempotencyRequest<String> request =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .idempotencyId(id)
            .body("request")
            .build()
            .idempotencyRequest();
    final IdempotencyAsynchronousRepositoryRedisAdapterImpl asynchronous =
        new IdempotencyAsynchronousRepositoryRedisAdapterImpl(
            asynchronousMapper, redisTemplate, configuration);

    Assertions.assertThat(statusAfterReserve(request, String.class)).isEqualTo(IdempotencyClaimStatus.CLAIMED);
    Assertions.assertThat(asynchronous.reserve(id)).isTrue();
    asynchronous.save(id);
    adapter.save(request, "result");
    asynchronous.delete(id);

    Mockito.verify(asynchronousMapper).toIdempotencyAsynchronousProcessingRedisData(id);
    Mockito.verify(asynchronousMapper).toIdempotencyAsynchronousCompletedRedisData(id);
    Mockito.verify(asynchronousMapper).toIdempotencyAsynchronousRedisData(id);
    Mockito.verify(mapper).toIdempotencySynchronousCompletedRedisData(request, "result");
    Assertions.assertThat(statusAfterReserve(request, String.class)).isEqualTo(IdempotencyClaimStatus.COMPLETED);
    Assertions.assertThat(completedResult(request, String.class)).contains("result");
  }

  @Test
  void concurrentDifferentBodiesHaveOneWinnerAndOneMismatch() throws Exception {
    final UUID id = new UUID(0L, 292);
    final IdempotencyRequest<String> first =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .idempotencyId(id).body("first").build().idempotencyRequest();
    final IdempotencyRequest<String> second =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .idempotencyId(id).body("second").build().idempotencyRequest();
    final CountDownLatch start = new CountDownLatch(1);
    try (final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
      final Future<IdempotencyClaimStatus> a =
          executor.submit(
              () -> {
                start.await();
                return statusAfterReserve(first, String.class);
              });
      final Future<IdempotencyClaimStatus> b =
          executor.submit(
              () -> {
                start.await();
                return statusAfterReserve(second, String.class);
              });
      start.countDown();
      Assertions.assertThat(List.of(a.get(10, TimeUnit.SECONDS), b.get(10, TimeUnit.SECONDS)))
          .containsExactlyInAnyOrder(
              IdempotencyClaimStatus.CLAIMED, IdempotencyClaimStatus.REQUEST_MISMATCH);
    }
  }

  @Test
  void differentBodiesWithSameIdReturnMismatchStatus() {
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

    Assertions.assertThat(statusAfterReserve(first, String.class)).isEqualTo(IdempotencyClaimStatus.CLAIMED);
    Assertions.assertThat(statusAfterReserve(second, String.class))
        .isEqualTo(IdempotencyClaimStatus.REQUEST_MISMATCH);
    adapter.save(first, "result");
    Assertions.assertThat(adapter.find(second, String.class).orElseThrow().value().status())
        .isEqualTo(IdempotencyClaimStatus.REQUEST_MISMATCH);
    Assertions.assertThat(statusAfterReserve(first, String.class)).isEqualTo(IdempotencyClaimStatus.COMPLETED);
    Assertions.assertThat(completedResult(first, String.class)).contains("result");
  }

  @Test
  void storesStructuredBodyAndReturnsStatusForDifferentFieldOrder() {
    final Map<String, Object> body = new LinkedHashMap<>();
    body.put("name", "Ada");
    body.put("details", Map.of("tags", List.of("one", "two")));
    final Map<String, Object> reordered = new LinkedHashMap<>();
    reordered.put("details", Map.of("tags", List.of("one", "two")));
    reordered.put("name", "Ada");
    final UUID id = new UUID(0L, 293);
    final IdempotencyRequest<Map<String, Object>> first =
        IdempotencyRequestTestDataBuilder.<Map<String, Object>>builder()
            .idempotencyId(id).body(body).build().idempotencyRequest();
    final IdempotencyRequest<Map<String, Object>> retry =
        IdempotencyRequestTestDataBuilder.<Map<String, Object>>builder()
            .idempotencyId(id).body(reordered).build().idempotencyRequest();
    final String key = mapper.toIdempotencySynchronousRedisData(first).key().getRedisKey();

    Assertions.assertThat(statusAfterReserve(first, String.class)).isEqualTo(IdempotencyClaimStatus.CLAIMED);
    final IdempotencySynchronousRedisValueVo<Object, String> stored =
        IdempotencySynchronousRedisValueVo.deserializeValue(redisTemplate.opsForValue().get(key), Object.class, String.class);
    Assertions.assertThat(stored.body()).isEqualTo(body);
    Assertions.assertThat(statusAfterReserve(retry, String.class))
        .isEqualTo(IdempotencyClaimStatus.REQUEST_MISMATCH);
    adapter.save(first, "result");
    Assertions.assertThat(adapter.find(retry, String.class).orElseThrow().value().status())
        .isEqualTo(IdempotencyClaimStatus.REQUEST_MISMATCH);
    Assertions.assertThat(completedResult(first, String.class)).contains("result");
  }

  @Test
  void returnsEmptyForInvalidStoredValues() {
    final IdempotencyRequest<String> request =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .idempotencyId(new UUID(0L, 285))
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
    final String key = mapper.toIdempotencySynchronousRedisData(request).key().getRedisKey();
    for (final String stored : List.of("not-json", "{}", "{\"status\":\"UNKNOWN\"}")) {
      redisTemplate.opsForValue().set(key, stored);
      Assertions.assertThat(adapter.find(request, String.class)).isEmpty();
    }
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

    final IdempotencyClaimStatus firstClaim = statusAfterReserve(request, TestResult.class);
    adapter.save(request, result);

    final IdempotencySynchronousRedisValueVo<String, TestResult> stored =
        IdempotencySynchronousRedisValueVo.deserializeValue(redisTemplate.opsForValue().get(key), String.class, TestResult.class);
    Assertions.assertThat(stored.body()).isEqualTo(request.body());
    Assertions.assertThat(stored.bodyFingerprint())
        .isEqualTo(IdempotencySynchronousRedisValueVo.fingerprintBody(request.body()));
    final Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);
    Assertions.assertThat(
            List.of(firstClaim, statusAfterReserve(request, TestResult.class),
                completedResult(request, TestResult.class), ttl >= 86390 && ttl <= 86400))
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
    statusAfterReserve(request, Map.class);
    adapter.save(request, Map.of("name", "Ada"));

    Assertions.assertThat(completedResult(request, Map.class).orElseThrow())
        .containsEntry("name", "Ada");
  }

  @Test
  void returnsEmptyForProcessingNullMissingResultsAndMalformedValues() {
    final IdempotencyRequest<String> request =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .idempotencyId(new UUID(0L, 289))
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
    final String key = mapper.toIdempotencySynchronousRedisData(request).key().getRedisKey();

    final List<Optional<TestResult>> results = new ArrayList<>();
    results.add(completedResult(request, TestResult.class));
    statusAfterReserve(request, TestResult.class);
    results.add(completedResult(request, TestResult.class));

    for (final String stored : List.of("not-json", "{}")) {
      redisTemplate.opsForValue().set(key, stored);
      Assertions.assertThat(completedResult(request, TestResult.class)).isEmpty();
    }

    final IdempotencySynchronousRedisValueVo<Object, TestResult> completedWithoutResult =
        IdempotencySynchronousRedisValueVoTestDataBuilder.<TestResult>builder()
            .status(IdempotencyClaimStatus.COMPLETED)
            .result(null)
            .build()
            .idempotencySynchronousRedisValueVo();
    redisTemplate.opsForValue().set(key, completedWithoutResult.serializeValue());
    results.add(completedResult(request, TestResult.class));

    redisTemplate.delete(key);
    statusAfterReserve(request, List.class);
    adapter.save(request, List.of("not a result object"));
    Assertions.assertThat(completedResult(request, TestResult.class)).isEmpty();
    Assertions.assertThat(results).containsOnly(Optional.empty()).hasSize(3);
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
    statusAfterReserve(request, String.class);
    adapter.save(request, "result");

    Awaitility.await()
        .atMost(Duration.ofSeconds(5))
        .until(() -> Boolean.FALSE.equals(redisTemplate.hasKey(key)));
    Assertions.assertThat(
            List.of(completedResult(request, String.class), statusAfterReserve(request, String.class)))
        .containsExactly(Optional.empty(), IdempotencyClaimStatus.CLAIMED);
  }

  @Test
  void completionAndReleaseDoNotCheckExistingReservation() {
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
    statusAfterReserve(request, String.class);
    final String key = mapper.toIdempotencySynchronousRedisData(request).key().getRedisKey();
    redisTemplate.delete(key);
    Assertions.assertThat(statusAfterReserve(other, String.class)).isEqualTo(IdempotencyClaimStatus.CLAIMED);

    adapter.save(request, "stale result");
    Assertions.assertThat(completedResult(request, String.class)).contains("stale result");
    adapter.delete(request);
    Assertions.assertThat(redisTemplate.hasKey(key)).isFalse();
    adapter.save(request, "result without claim");
    Assertions.assertThat(completedResult(request, String.class))
        .contains("result without claim");
    adapter.delete(request);
    Assertions.assertThat(statusAfterReserve(other, String.class)).isEqualTo(IdempotencyClaimStatus.CLAIMED);
    adapter.save(other, "other result");
    Assertions.assertThat(completedResult(other, String.class)).contains("other result");
  }

  @Test
  void releaseRemovesProcessingAndCompletedReservations() {
    final IdempotencyRequest<String> request =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .idempotencyId(new UUID(0L, 294))
            .body("request")
            .build()
            .idempotencyRequest();

    Assertions.assertThat(statusAfterReserve(request, String.class)).isEqualTo(IdempotencyClaimStatus.CLAIMED);
    adapter.delete(request);
    Assertions.assertThat(statusAfterReserve(request, String.class)).isEqualTo(IdempotencyClaimStatus.CLAIMED);
    adapter.save(request, "result");
    adapter.delete(request);
    final String key = mapper.toIdempotencySynchronousRedisData(request).key().getRedisKey();
    Assertions.assertThat(redisTemplate.hasKey(key))
        .isFalse();
    Assertions.assertThat(statusAfterReserve(request, String.class)).isEqualTo(IdempotencyClaimStatus.CLAIMED);
  }

  private <T> IdempotencyClaimStatus statusAfterReserve(
      final IdempotencyRequest<?> request, final Class<T> resultType) {
    if (adapter.reserve(request)) {
      return IdempotencyClaimStatus.CLAIMED;
    }
    return adapter.find(request, resultType).orElseThrow().value().status();
  }

  private <T> Optional<T> completedResult(
      final IdempotencyRequest<?> request, final Class<T> resultType) {
    return adapter
    .find(request, resultType)
    .map(IdempotencyResult::value)
    .map(IdempotencyResultValue::result)
    .orElse(Optional.empty());
  }

  record TestResult(UUID id, OffsetDateTime createdAt, List<String> values) {}
}
