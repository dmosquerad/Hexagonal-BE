package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyResult;
import com.architecture.hexagonal.domain.port.out.configuration.IdempotencyConfigurationPort;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencySynchronousRepositoryPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.idempotency.IdempotencySynchronousRedisData;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencySynchronousRedisValueVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.converter.IdempotencyResultConverter;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.idempotency.IdempotencySynchronousRedisMapper;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.message.IdempotencyRedisLogMessage;
import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
@Slf4j
public class IdempotencySynchronousRepositoryRedisAdapterImpl
    implements IdempotencySynchronousRepositoryPort {
  private final IdempotencySynchronousRedisMapper idempotencySynchronousRedisMapper;
  private final StringRedisTemplate stringRedisTemplate;
  private final IdempotencyConfigurationPort idempotencyConfigurationPort;

  @Override
  public <T> Optional<IdempotencyResult<T>> find(
      final @NonNull IdempotencyRequest<?> requestSnapshot, final @NonNull Class<T> resultType) {
    final IdempotencySynchronousRedisData<Object, Void> redisDao =
        idempotencySynchronousRedisMapper.toIdempotencySynchronousRedisData(requestSnapshot);
    final String stored = stringRedisTemplate.opsForValue().get(redisDao.key().getRedisKey());
    if (Objects.isNull(stored)) {
      return Optional.empty();
    }
    final IdempotencySynchronousRedisValueVo<Object, T> value;
    try {
      value = IdempotencySynchronousRedisValueVo.deserializeValue(stored, Object.class, resultType);
    } catch (final IllegalStateException failure) {
      log.warn(
          IdempotencyRedisLogMessage.UNABLE_TO_DESERIALIZE_IDEMPOTENCY_ENTRY_LOG_MESSAGE,
          redisDao.key(),
          failure);
      return Optional.empty();
    }
    if (!IdempotencySynchronousRedisValueVo.fingerprintBody(requestSnapshot.body())
        .equals(value.bodyFingerprint())) {
      return Optional.of(
          IdempotencyResultConverter.idempotencyResult(
              requestSnapshot.idempotencyId(),
              IdempotencyClaimStatus.REQUEST_MISMATCH,
              Optional.empty()));
    }
    return Optional.of(
        IdempotencyResultConverter.idempotencyResult(
            requestSnapshot.idempotencyId(), value.status(), Optional.ofNullable(value.result())));
  }

  @Override
  public boolean reserve(final @NonNull IdempotencyRequest<?> requestSnapshot) {
    final IdempotencySynchronousRedisData<?, Void> redisDao =
        idempotencySynchronousRedisMapper.toIdempotencySynchronousProcessingRedisData(
            requestSnapshot);
    final String key = redisDao.key().getRedisKey();
    final String processing;
    try {
      processing = redisDao.value().serializeValue();
    } catch (final IllegalStateException failure) {
      log.warn(
          IdempotencyRedisLogMessage.UNABLE_TO_SERIALIZE_IDEMPOTENCY_RESERVATION_LOG_MESSAGE,
          redisDao.key(),
          failure);
      return true;
    }
    final Duration processingTtl =
        idempotencyConfigurationPort.getTtlConfiguration().processingTtl();
    return stringRedisTemplate.opsForValue().setIfAbsent(key, processing, processingTtl);
  }

  @Override
  public <T> void save(
      final @NonNull IdempotencyRequest<?> requestSnapshot, final @NonNull T result) {
    final IdempotencySynchronousRedisData<Object, Object> redisDao =
        idempotencySynchronousRedisMapper.toIdempotencySynchronousCompletedRedisData(
            requestSnapshot, result);
    final String completed;
    try {
      completed = redisDao.value().serializeValue();
    } catch (final IllegalStateException failure) {
      log.warn(
          IdempotencyRedisLogMessage.UNABLE_TO_SERIALIZE_COMPLETED_IDEMPOTENCY_ENTRY_LOG_MESSAGE,
          redisDao.key(),
          failure);
      return;
    }

    stringRedisTemplate
        .opsForValue()
        .set(
            redisDao.key().getRedisKey(),
            completed,
            idempotencyConfigurationPort.getTtlConfiguration().completedTtl());
  }

  @Override
  public void delete(final @NonNull IdempotencyRequest<?> requestSnapshot) {
    final IdempotencySynchronousRedisData<?, Void> redisDao =
        idempotencySynchronousRedisMapper.toIdempotencySynchronousRedisData(requestSnapshot);
    stringRedisTemplate.delete(redisDao.key().getRedisKey());
  }
}
