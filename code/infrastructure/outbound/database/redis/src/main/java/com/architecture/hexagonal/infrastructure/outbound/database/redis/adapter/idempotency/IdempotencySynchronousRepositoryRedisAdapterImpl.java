package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency;

import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.exception.IdempotencyRequestConflictException;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyTtlConfigurationVo;
import com.architecture.hexagonal.domain.port.out.configuration.IdempotencyConfigurationPort;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencySynchronousRepositoryPort;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SessionCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Repository;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Repository
@RequiredArgsConstructor
public class IdempotencySynchronousRepositoryRedisAdapterImpl
    implements IdempotencySynchronousRepositoryPort {

  private final StringRedisTemplate stringRedisTemplate;
  private final RedisTemplate<String, Object> idempotencyResultRedisTemplate;
  private final IdempotencyConfigurationPort idempotencyConfigurationPort;
  private final ObjectMapper objectMapper;

  @Override
  public IdempotencyClaimStatus claim(final @NonNull IdempotencyRequest<?> requestSnapshot) {
    final UUID idempotencyId = requestSnapshot.idempotencyId();
    final IdempotencyTtlConfigurationVo ttlConfiguration =
        idempotencyConfigurationPort.getTtlConfiguration();
    final String statusKey = IdempotencyRedisSupport.synchronousKey(idempotencyId);
    final String requestKey = IdempotencyRedisSupport.synchronousRequestKey(idempotencyId);
    final Map<String, String> requestFields = requestFields(requestSnapshot);

    for (int attempt = 0; attempt < IdempotencyRedisSupport.MAX_CLAIM_ATTEMPTS; attempt++) {
      final IdempotencyClaimStatus claimStatus =
          stringRedisTemplate.execute(
              new SessionCallback<>() {
                @Override
                @SuppressWarnings({"rawtypes", "unchecked"})
                public IdempotencyClaimStatus execute(final RedisOperations operations) {
                  operations.watch(List.of(statusKey, requestKey));
                  final ValueOperations<String, String> statusOperations = operations.opsForValue();
                  final String existingStatus = statusOperations.get(statusKey);
                  if (existingStatus != null) {
                    final Map<Object, Object> storedRequest =
                        operations.opsForHash().entries(requestKey);
                    operations.unwatch();
                    verifyRequestFields(storedRequest, requestFields);
                    return IdempotencyRedisSupport.parseStatus(existingStatus).status();
                  }

                  operations.multi();
                  operations.opsForHash().putAll(requestKey, requestFields);
                  operations.expire(requestKey, ttlConfiguration.processingTtl());
                  statusOperations.set(
                      statusKey,
                      IdempotencyClaimStatus.PROCESSING.name(),
                      ttlConfiguration.processingTtl());
                  return operations.exec() == null ? null : IdempotencyClaimStatus.CLAIMED;
                }
              });
      if (claimStatus != null) {
        return claimStatus;
      }
    }

    throw new IllegalStateException(IdempotencyRedisSupport.CLAIM_RETRY_EXHAUSTED_MESSAGE);
  }

  @Override
  public <T> void complete(
      final @NonNull IdempotencyRequest<?> requestSnapshot, final @NonNull T result) {
    final UUID idempotencyId = requestSnapshot.idempotencyId();
    final IdempotencyTtlConfigurationVo ttlConfiguration =
        idempotencyConfigurationPort.getTtlConfiguration();
    final String statusKey = IdempotencyRedisSupport.synchronousKey(idempotencyId);
    final String requestKey = IdempotencyRedisSupport.synchronousRequestKey(idempotencyId);
    idempotencyResultRedisTemplate
        .opsForValue()
        .set(
            IdempotencyRedisSupport.synchronousResultKey(idempotencyId),
            result,
            ttlConfiguration.completedTtl());
    stringRedisTemplate
        .opsForValue()
        .set(statusKey, IdempotencyClaimStatus.COMPLETED.name(), ttlConfiguration.completedTtl());
    if (!Boolean.TRUE.equals(
        stringRedisTemplate.expire(requestKey, ttlConfiguration.completedTtl()))) {
      throw new IllegalStateException(
          IdempotencyRedisSupport.REQUEST_SNAPSHOT_TTL_UPDATE_FAILURE_MESSAGE);
    }
  }

  @Override
  public <T> T getCompletedResult(
      final @NonNull IdempotencyRequest<?> requestSnapshot, final @NonNull Class<T> resultType) {
    final UUID idempotencyId = requestSnapshot.idempotencyId();
    verifyRequestSnapshot(requestSnapshot);

    final String status =
        stringRedisTemplate
            .opsForValue()
            .get(IdempotencyRedisSupport.synchronousKey(idempotencyId));
    if (status == null
        || !IdempotencyClaimStatus.COMPLETED.equals(
            IdempotencyRedisSupport.parseStatus(status).status())) {
      throw new IllegalStateException(IdempotencyRedisSupport.COMPLETED_RESULT_MISSING_MESSAGE);
    }

    final Object storedResult =
        idempotencyResultRedisTemplate
            .opsForValue()
            .get(IdempotencyRedisSupport.synchronousResultKey(idempotencyId));
    if (storedResult == null) {
      throw new IllegalStateException(IdempotencyRedisSupport.COMPLETED_RESULT_MISSING_MESSAGE);
    }
    return resultType.cast(storedResult);
  }

  @Override
  public void release(final @NonNull IdempotencyRequest<?> requestSnapshot) {
    final UUID idempotencyId = requestSnapshot.idempotencyId();
    stringRedisTemplate.delete(IdempotencyRedisSupport.synchronousKey(idempotencyId));
    stringRedisTemplate.delete(IdempotencyRedisSupport.synchronousRequestKey(idempotencyId));
    idempotencyResultRedisTemplate.delete(
        IdempotencyRedisSupport.synchronousResultKey(idempotencyId));
  }

  private void verifyRequestSnapshot(final IdempotencyRequest<?> requestSnapshot) {
    final HashOperations<String, String, String> hashOperations = stringRedisTemplate.opsForHash();
    final Map<String, String> storedRequest =
        hashOperations.entries(
            IdempotencyRedisSupport.synchronousRequestKey(requestSnapshot.idempotencyId()));
    if (storedRequest.isEmpty()) {
      throw new IllegalStateException(IdempotencyRedisSupport.REQUEST_SNAPSHOT_MISSING_MESSAGE);
    }

    verifyRequestFields(storedRequest, requestFields(requestSnapshot));
  }

  private void verifyRequestFields(
      final Map<?, ?> storedRequest, final Map<String, String> requestFields) {
    if (storedRequest.isEmpty()) {
      throw new IllegalStateException(IdempotencyRedisSupport.REQUEST_SNAPSHOT_MISSING_MESSAGE);
    }
    if (!requestFields.entrySet().stream()
        .allMatch(entry -> Objects.equals(storedRequest.get(entry.getKey()), entry.getValue()))) {
      throw new IdempotencyRequestConflictException(
          ExceptionMessage.IDEMPOTENCY_REQUEST_CONFLICT_MESSAGE);
    }
  }

  private Map<String, String> requestFields(final IdempotencyRequest<?> requestSnapshot) {
    return Map.of(
        IdempotencyRedisSupport.REQUEST_FIELD_IDEMPOTENCY_ID,
        requestSnapshot.idempotencyId().toString(),
        IdempotencyRedisSupport.REQUEST_FIELD_METHOD,
        Objects.requireNonNull(requestSnapshot.method(), "Request method must not be null"),
        IdempotencyRedisSupport.REQUEST_FIELD_PATH,
        Objects.requireNonNull(requestSnapshot.path(), "Request path must not be null"),
        IdempotencyRedisSupport.REQUEST_FIELD_BODY,
        serializeBody(requestSnapshot.body()));
  }

  private String serializeBody(final Object body) {
    try {
      return objectMapper.writeValueAsString(body);
    } catch (final JacksonException failure) {
      throw new IllegalStateException("Could not serialize idempotency request body", failure);
    }
  }
}
