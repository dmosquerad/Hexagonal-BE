package com.architecture.hexagonal.infrastructure.outbound.database.redis.repository.inbox;

import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.domain.port.out.constants.MongoQualifier;
import com.architecture.hexagonal.domain.port.out.repository.inbox.InboxRepositoryReadPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.cache.RedisCacheNames;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.inbox.InboxDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.inbox.InboxRedisMapper;
import java.util.List;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class InboxRedisReadRepository {

  @Qualifier(MongoQualifier.INBOX_REPOSITORY_READ_MONGODB_ADAPTER)
  private final InboxRepositoryReadPort mongodbReadPort;

  private final InboxRedisMapper inboxRedisMapper;

  @Cacheable(cacheNames = RedisCacheNames.INBOX_READ, key = "#p0.name() + ':' + #p1.name()")
  public List<InboxDao> findByStatusAndAggregateType(
      final @NonNull StatusVo status, final @NonNull AggregateTypeVo aggregateType) {
    return mongodbReadPort.findByStatusAndAggregateType(status, aggregateType).stream()
        .map(inboxRedisMapper::toInboxDao)
        .toList();
  }
}
