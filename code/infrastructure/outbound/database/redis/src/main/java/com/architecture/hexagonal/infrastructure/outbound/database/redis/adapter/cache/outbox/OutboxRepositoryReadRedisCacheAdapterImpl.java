package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.cache.outbox;

import com.architecture.hexagonal.domain.model.criteria.outbox.OutboxStatusAndAggregateCriteria;
import com.architecture.hexagonal.domain.model.entity.outbox.Outbox;
import com.architecture.hexagonal.domain.port.out.repository.outbox.OutboxRepositoryReadPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.outbox.OutboxRedisMapper;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.repository.outbox.OutboxRedisReadRepository;
import java.util.List;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

@Repository
@Primary
@RequiredArgsConstructor
public class OutboxRepositoryReadRedisCacheAdapterImpl implements OutboxRepositoryReadPort {

  private final OutboxRedisReadRepository cacheRepository;
  private final OutboxRedisMapper outboxRedisMapper;

  @Override
  public List<Outbox> findByStatusAndAggregateType(
      final @NonNull OutboxStatusAndAggregateCriteria criteria) {
    return cacheRepository.findByStatusAndAggregateType(criteria).stream()
        .map(outboxRedisMapper::toOutbox)
        .toList();
  }
}
