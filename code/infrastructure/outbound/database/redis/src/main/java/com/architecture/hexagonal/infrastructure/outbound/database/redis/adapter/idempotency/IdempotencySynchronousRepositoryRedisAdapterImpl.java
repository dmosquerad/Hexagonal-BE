package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.port.out.configuration.IdempotencyConfigurationPort;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencySynchronousRepositoryPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.idempotency.IdempotencySynchronousRedisData;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencySynchronousRedisValueVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.idempotency.IdempotencySynchronousRedisMapper;
import java.time.Duration;
import java.util.Optional;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class IdempotencySynchronousRepositoryRedisAdapterImpl
    implements IdempotencySynchronousRepositoryPort {
  private final IdempotencySynchronousRedisMapper idempotencySynchronousRedisMapper;
  private final StringRedisTemplate stringRedisTemplate;
  private final IdempotencyConfigurationPort idempotencyConfigurationPort;

  @Override
  public <T> IdempotencyClaimStatus claim(
      final @NonNull IdempotencyRequest<?> requestSnapshot, final @NonNull Class<T> resultType) {
    final IdempotencySynchronousRedisData<?, Void> redisDao =
        idempotencySynchronousRedisMapper.toIdempotencySynchronousProcessingRedisData(
            requestSnapshot);
    final String key = redisDao.key().getRedisKey();
    final String processing = redisDao.value().serializeValue();
    final Duration processingTtl =
        idempotencyConfigurationPort.getTtlConfiguration().processingTtl();

    final boolean claimed =
        stringRedisTemplate.opsForValue().setIfAbsent(key, processing, processingTtl);
    if (claimed) {
      return IdempotencyClaimStatus.CLAIMED;
    }

    final String existing = stringRedisTemplate.opsForValue().get(key);
    final IdempotencySynchronousRedisValueVo<T> existingValue =
        IdempotencySynchronousRedisValueVo.deserializeValue(existing, resultType);
    return existingValue.status();
  }

  @Override
  public <T> void complete(
      final @NonNull IdempotencyRequest<?> requestSnapshot, final @NonNull T result) {
    final IdempotencySynchronousRedisData<?, ?> redisDao =
        idempotencySynchronousRedisMapper.toIdempotencySynchronousCompletedRedisData(
            requestSnapshot, result);

    stringRedisTemplate
        .opsForValue()
        .set(
            redisDao.key().getRedisKey(),
            redisDao.value().serializeValue(),
            idempotencyConfigurationPort.getTtlConfiguration().completedTtl());
  }

  @Override
  public <T> Optional<T> getCompletedResult(
      final @NonNull IdempotencyRequest<?> requestSnapshot, final @NonNull Class<T> resultType) {
    final IdempotencySynchronousRedisData<?, Void> redisDao =
        idempotencySynchronousRedisMapper.toIdempotencySynchronousRedisData(requestSnapshot);
    final String stored = stringRedisTemplate.opsForValue().get(redisDao.key().getRedisKey());
    final IdempotencySynchronousRedisValueVo<T> value =
        IdempotencySynchronousRedisValueVo.deserializeValue(stored, resultType);
    return Optional.ofNullable(value).map(IdempotencySynchronousRedisValueVo::result);
  }

  @Override
  public void release(final @NonNull IdempotencyRequest<?> requestSnapshot) {
    final IdempotencySynchronousRedisData<?, Void> redisDao =
        idempotencySynchronousRedisMapper.toIdempotencySynchronousRedisData(requestSnapshot);

    stringRedisTemplate.delete(redisDao.key().getRedisKey());
  }
}
