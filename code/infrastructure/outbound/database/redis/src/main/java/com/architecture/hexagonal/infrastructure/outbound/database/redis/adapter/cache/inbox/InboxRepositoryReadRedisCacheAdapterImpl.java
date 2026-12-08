package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.cache.inbox;

import com.architecture.hexagonal.domain.model.entity.inbox.Inbox;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.domain.port.out.repository.inbox.InboxRepositoryReadPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.inbox.InboxRedisMapper;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.repository.inbox.InboxRedisReadRepository;
import java.util.List;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

@Repository
@Primary
@RequiredArgsConstructor
public class InboxRepositoryReadRedisCacheAdapterImpl implements InboxRepositoryReadPort {

  private final InboxRedisReadRepository cacheRepository;
  private final InboxRedisMapper inboxRedisMapper;

  @Override
  public List<Inbox> findByStatusAndAggregateType(
      final @NonNull StatusVo status, final @NonNull AggregateTypeVo aggregateType) {
    return cacheRepository.findByStatusAndAggregateType(status, aggregateType).stream()
        .map(inboxRedisMapper::toInbox)
        .toList();
  }
}
