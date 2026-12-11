package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyTtlConfigurationVo;
import com.architecture.hexagonal.domain.port.out.configuration.IdempotencyConfigurationPort;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencyAsynchronousRepositoryPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.idempotency.IdempotencyAsynchronousRedisData;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencyAsynchronousRedisValueVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.idempotency.IdempotencyAsynchronousRedisMapper;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class IdempotencyAsynchronousRepositoryRedisAdapterImpl
    implements IdempotencyAsynchronousRepositoryPort {

  private final IdempotencyAsynchronousRedisMapper idempotencyAsynchronousRedisMapper;
  private final StringRedisTemplate stringRedisTemplate;
  private final IdempotencyConfigurationPort idempotencyConfigurationPort;

  @Override
  public IdempotencyClaimStatus claim(final @NonNull UUID idempotencyId) {
    final IdempotencyAsynchronousRedisData redisDao =
        idempotencyAsynchronousRedisMapper.toIdempotencyAsynchronousProcessingRedisData(
            idempotencyId);
    final String key = redisDao.key().getRedisKey();

    final boolean claimed =
        stringRedisTemplate
            .opsForValue()
            .setIfAbsent(
                key,
                redisDao.value().serializeValue(),
                idempotencyConfigurationPort.getTtlConfiguration().processingTtl());

    if (claimed) {
      return IdempotencyClaimStatus.CLAIMED;
    }

    final String existingStatus = stringRedisTemplate.opsForValue().get(key);
    return IdempotencyAsynchronousRedisValueVo.deserializeValue(existingStatus).status();
  }

  @Override
  public void complete(final @NonNull UUID idempotencyId) {
    final IdempotencyAsynchronousRedisData redisDao =
        idempotencyAsynchronousRedisMapper.toIdempotencyAsynchronousCompletedRedisData(
            idempotencyId);
    final IdempotencyTtlConfigurationVo ttlConfiguration =
        idempotencyConfigurationPort.getTtlConfiguration();

    stringRedisTemplate
        .opsForValue()
        .set(
            redisDao.key().getRedisKey(),
            redisDao.value().serializeValue(),
            ttlConfiguration.completedTtl());
  }

  @Override
  public void release(final @NonNull UUID idempotencyId) {
    final IdempotencyAsynchronousRedisData redisDao =
        idempotencyAsynchronousRedisMapper.toIdempotencyAsynchronousRedisData(idempotencyId);

    stringRedisTemplate.delete(redisDao.key().getRedisKey());
  }
}
