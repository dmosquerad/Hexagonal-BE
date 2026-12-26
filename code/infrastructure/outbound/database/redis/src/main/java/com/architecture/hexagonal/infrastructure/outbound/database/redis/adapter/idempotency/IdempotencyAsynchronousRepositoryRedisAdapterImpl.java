package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyResult;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyTtlConfigurationVo;
import com.architecture.hexagonal.domain.port.out.configuration.IdempotencyConfigurationPort;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencyAsynchronousRepositoryPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.idempotency.IdempotencyAsynchronousRedisData;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencyAsynchronousRedisValueVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.idempotency.IdempotencyAsynchronousRedisMapper;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.message.IdempotencyRedisLogMessage;
import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
@Slf4j
public class IdempotencyAsynchronousRepositoryRedisAdapterImpl
    implements IdempotencyAsynchronousRepositoryPort {

  private final IdempotencyAsynchronousRedisMapper idempotencyAsynchronousRedisMapper;
  private final StringRedisTemplate stringRedisTemplate;
  private final IdempotencyConfigurationPort idempotencyConfigurationPort;

  @Override
  public Optional<IdempotencyResult<Void>> find(final @NonNull UUID idempotencyId) {
    final IdempotencyAsynchronousRedisData redisDao =
        idempotencyAsynchronousRedisMapper.toIdempotencyAsynchronousRedisData(idempotencyId);
    final String existingValue =
        stringRedisTemplate.opsForValue().get(redisDao.key().getRedisKey());
    if (Objects.isNull(existingValue)) {
      return Optional.empty();
    }
    final IdempotencyClaimStatus status;
    try {
      status = IdempotencyAsynchronousRedisValueVo.deserializeValue(existingValue).status();
    } catch (final IllegalStateException failure) {
      log.warn(
          IdempotencyRedisLogMessage.UNABLE_TO_DESERIALIZE_IDEMPOTENCY_ENTRY_LOG_MESSAGE,
          redisDao.key(),
          failure);
      return Optional.empty();
    }
    return Optional.of(
        idempotencyAsynchronousRedisMapper.toIdempotencyResult(idempotencyId, status));
  }

  @Override
  public boolean reserve(final @NonNull UUID idempotencyId) {
    final IdempotencyAsynchronousRedisData redisDao =
        idempotencyAsynchronousRedisMapper.toIdempotencyAsynchronousProcessingRedisData(
            idempotencyId);
    final String key = redisDao.key().getRedisKey();
    final String processing;
    try {
      processing = redisDao.value().serializeValue();
    } catch (final IllegalStateException failure) {
      log.warn(
          IdempotencyRedisLogMessage.UNABLE_TO_SERIALIZE_IDEMPOTENCY_RESERVATION_LOG_MESSAGE,
          key,
          failure);
      return true;
    }
    final Duration processingTtl =
        idempotencyConfigurationPort.getTtlConfiguration().processingTtl();

    return stringRedisTemplate.opsForValue().setIfAbsent(key, processing, processingTtl);
  }

  @Override
  public void save(final @NonNull UUID idempotencyId) {
    final IdempotencyAsynchronousRedisData redisDao =
        idempotencyAsynchronousRedisMapper.toIdempotencyAsynchronousCompletedRedisData(
            idempotencyId);
    final IdempotencyTtlConfigurationVo ttlConfiguration =
        idempotencyConfigurationPort.getTtlConfiguration();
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
        .set(redisDao.key().getRedisKey(), completed, ttlConfiguration.completedTtl());
  }

  @Override
  public void delete(final @NonNull UUID idempotencyId) {
    final IdempotencyAsynchronousRedisData redisDao =
        idempotencyAsynchronousRedisMapper.toIdempotencyAsynchronousRedisData(idempotencyId);

    stringRedisTemplate.delete(redisDao.key().getRedisKey());
  }
}
