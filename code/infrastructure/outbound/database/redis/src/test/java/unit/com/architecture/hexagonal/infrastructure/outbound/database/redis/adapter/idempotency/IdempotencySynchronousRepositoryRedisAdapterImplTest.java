package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyRequestTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyTtlConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.exception.IdempotencyRequestConflictException;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.port.out.configuration.IdempotencyConfigurationPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.naming.RedisIdempotencyNames;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import tools.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
class IdempotencySynchronousRepositoryRedisAdapterImplTest {

  private static final Duration COMPLETED_TTL = Duration.ofHours(24);
  private static final Map<Object, Object> REQUEST_FIELDS =
      Map.of(
          "idempotencyId", "00000000-0000-0000-0000-000000000001",
          "method", "POST",
          "path", "/users",
          "body", "\"test@example.com|Test User\"");
  private static final Map<String, String> RESULT = Map.of("name", "Ada");

  @Mock private StringRedisTemplate stringRedisTemplate;
  @Mock private HashOperations<String, Object, Object> requestHashOperations;
  @Mock private RedisTemplate<String, Object> idempotencyResultRedisTemplate;
  @Mock private ValueOperations<String, String> statusValueOperations;
  @Mock private ValueOperations<String, Object> resultValueOperations;
  @Mock private IdempotencyConfigurationPort idempotencyConfigurationPort;

  private final ObjectMapper objectMapper = new ObjectMapper();

  @Test
  void completeShouldStoreResultStatusAndRefreshRequestSnapshotTtl() {
    final IdempotencyRequest<String> requestSnapshot = requestSnapshot();
    final String statusKey = statusKey(requestSnapshot);
    final String requestKey = requestKey(requestSnapshot);
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    when(idempotencyResultRedisTemplate.opsForValue()).thenReturn(resultValueOperations);
    when(stringRedisTemplate.opsForValue()).thenReturn(statusValueOperations);
    when(stringRedisTemplate.expire(requestKey, COMPLETED_TTL)).thenReturn(true);

    adapter().complete(requestSnapshot, RESULT);

    verify(resultValueOperations).set(resultKey(requestSnapshot), RESULT, COMPLETED_TTL);
    verify(statusValueOperations)
        .set(statusKey, IdempotencyClaimStatus.COMPLETED.name(), COMPLETED_TTL);
    verify(stringRedisTemplate).expire(requestKey, COMPLETED_TTL);
  }

  @Test
  void completeShouldFailWhenRequestSnapshotTtlCannotBeExtended() {
    final IdempotencyRequest<String> requestSnapshot = requestSnapshot();
    when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    when(idempotencyResultRedisTemplate.opsForValue()).thenReturn(resultValueOperations);
    when(stringRedisTemplate.opsForValue()).thenReturn(statusValueOperations);
    when(stringRedisTemplate.expire(requestKey(requestSnapshot), COMPLETED_TTL)).thenReturn(false);

    assertThatThrownBy(() -> adapter().complete(requestSnapshot, RESULT))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage(IdempotencyRedisSupport.REQUEST_SNAPSHOT_TTL_UPDATE_FAILURE_MESSAGE);
  }

  @Test
  void getCompletedResultShouldVerifyAllRequestFieldsBeforeReturningResult() {
    final IdempotencyRequest<String> requestSnapshot = requestSnapshot();
    when(stringRedisTemplate.opsForHash()).thenReturn(requestHashOperations);
    when(requestHashOperations.entries(requestKey(requestSnapshot))).thenReturn(REQUEST_FIELDS);
    when(stringRedisTemplate.opsForValue()).thenReturn(statusValueOperations);
    when(statusValueOperations.get(statusKey(requestSnapshot)))
        .thenReturn(IdempotencyClaimStatus.COMPLETED.name());
    when(idempotencyResultRedisTemplate.opsForValue()).thenReturn(resultValueOperations);
    when(resultValueOperations.get(resultKey(requestSnapshot))).thenReturn(RESULT);

    assertThat(adapter().getCompletedResult(requestSnapshot, Map.class)).isSameAs(RESULT);
  }

  @Test
  void getCompletedResultShouldRejectRequestWhenAnyStoredFieldDiffers() {
    final IdempotencyRequest<String> requestSnapshot = requestSnapshot();
    final Map<Object, Object> mismatchedFields =
        Map.of(
            "idempotencyId", "00000000-0000-0000-0000-000000000001",
            "method", "POST",
            "path", "/users",
            "body", "\"different body\"");
    when(stringRedisTemplate.opsForHash()).thenReturn(requestHashOperations);
    when(requestHashOperations.entries(requestKey(requestSnapshot))).thenReturn(mismatchedFields);

    assertThatThrownBy(() -> adapter().getCompletedResult(requestSnapshot, Map.class))
        .isInstanceOf(IdempotencyRequestConflictException.class);
  }

  @Test
  void releaseShouldDeleteStatusRequestAndResultKeys() {
    final IdempotencyRequest<String> requestSnapshot = requestSnapshot();

    adapter().release(requestSnapshot);

    verify(stringRedisTemplate).delete(statusKey(requestSnapshot));
    verify(stringRedisTemplate).delete(requestKey(requestSnapshot));
    verify(idempotencyResultRedisTemplate).delete(resultKey(requestSnapshot));
  }

  private IdempotencySynchronousRepositoryRedisAdapterImpl adapter() {
    return new IdempotencySynchronousRepositoryRedisAdapterImpl(
        stringRedisTemplate,
        idempotencyResultRedisTemplate,
        idempotencyConfigurationPort,
        objectMapper);
  }

  private IdempotencyRequest<String> requestSnapshot() {
    return IdempotencyRequestTestDataBuilder.builder()
        .idempotencyId(UUID.fromString("00000000-0000-0000-0000-000000000001"))
        .build()
        .idempotencyRequest();
  }

  private String statusKey(final IdempotencyRequest<?> requestSnapshot) {
    return RedisIdempotencyNames.KEY_PREFIX_SYNCHRONOUS + requestSnapshot.idempotencyId();
  }

  private String requestKey(final IdempotencyRequest<?> requestSnapshot) {
    return statusKey(requestSnapshot) + RedisIdempotencyNames.KEY_SUFFIX_REQUEST;
  }

  private String resultKey(final IdempotencyRequest<?> requestSnapshot) {
    return statusKey(requestSnapshot) + RedisIdempotencyNames.KEY_SUFFIX_RESULT;
  }
}
