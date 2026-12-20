package com.architecture.hexagonal.infrastructure.outbound.database.redis.repository.outbox;

import com.architecture.hexagonal.domain.model.criteria.outbox.OutboxStatusAndAggregateCriteria;
import com.architecture.hexagonal.domain.port.out.constants.MongoQualifier;
import com.architecture.hexagonal.domain.port.out.repository.outbox.OutboxRepositoryReadPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.cache.RedisCacheNames;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.outbox.OutboxDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.outbox.OutboxRedisMapper;
import java.util.List;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class OutboxRedisReadRepository {

  @Qualifier(MongoQualifier.OUTBOX_REPOSITORY_READ_MONGODB_ADAPTER)
  private final OutboxRepositoryReadPort mongodbReadPort;

  private final OutboxRedisMapper outboxRedisMapper;

  @Cacheable(
      cacheNames = RedisCacheNames.OUTBOX_READ,
      key = "#p0.aggregateType().name() + ':' + #p0.status().name()")
  public List<OutboxDao> findByStatusAndAggregateType(
      final @NonNull OutboxStatusAndAggregateCriteria criteria) {
    return mongodbReadPort.findByStatusAndAggregateType(criteria).stream()
        .map(outboxRedisMapper::toOutboxDao)
        .toList();
  }
}
