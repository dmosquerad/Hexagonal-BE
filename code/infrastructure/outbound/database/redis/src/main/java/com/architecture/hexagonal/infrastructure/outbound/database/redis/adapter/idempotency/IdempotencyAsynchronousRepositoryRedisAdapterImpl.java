package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyTtlConfigurationVo;
import com.architecture.hexagonal.domain.port.out.configuration.IdempotencyConfigurationPort;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencyAsynchronousRepositoryPort;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class IdempotencyAsynchronousRepositoryRedisAdapterImpl
    implements IdempotencyAsynchronousRepositoryPort {

  private final StringRedisTemplate stringRedisTemplate;
  private final RedisTemplate<String, Object> idempotencyResultRedisTemplate;
  private final IdempotencyConfigurationPort idempotencyConfigurationPort;

  @Override
  public IdempotencyClaimStatus claim(final @NonNull UUID idempotencyId) {
    final ValueOperations<String, String> valueOperations = stringRedisTemplate.opsForValue();
    final String key = IdempotencyRedisSupport.key(idempotencyId);
    final Boolean claimed =
        valueOperations.setIfAbsent(
            key,
            IdempotencyClaimStatus.PROCESSING.name(),
            idempotencyConfigurationPort.getTtlConfiguration().processingTtl());
    if (claimed == null) {
      throw new IllegalStateException(IdempotencyRedisSupport.CLAIM_RESULT_MISSING_MESSAGE);
    }
    if (claimed) {
      return IdempotencyClaimStatus.CLAIMED;
    }

    final String existingStatus = valueOperations.get(key);
    if (existingStatus == null) {
      return IdempotencyClaimStatus.PROCESSING;
    }
    return IdempotencyRedisSupport.parseStatus(existingStatus).status();
  }

  @Override
  public void complete(final @NonNull UUID idempotencyId) {
    idempotencyResultRedisTemplate.delete(IdempotencyRedisSupport.resultKey(idempotencyId));
    final String key = IdempotencyRedisSupport.key(idempotencyId);
    final IdempotencyTtlConfigurationVo ttlConfiguration =
        idempotencyConfigurationPort.getTtlConfiguration();
    stringRedisTemplate
        .opsForValue()
        .set(key, IdempotencyClaimStatus.COMPLETED.name(), ttlConfiguration.completedTtl());
  }

  @Override
  public void release(final @NonNull UUID idempotencyId) {
    stringRedisTemplate.delete(IdempotencyRedisSupport.key(idempotencyId));
    idempotencyResultRedisTemplate.delete(IdempotencyRedisSupport.resultKey(idempotencyId));
  }
}
