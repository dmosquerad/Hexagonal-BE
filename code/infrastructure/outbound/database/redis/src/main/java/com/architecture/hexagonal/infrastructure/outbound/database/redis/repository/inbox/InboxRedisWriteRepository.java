package com.architecture.hexagonal.infrastructure.outbound.database.redis.repository.inbox;

import com.architecture.hexagonal.domain.port.out.constants.MongoQualifier;
import com.architecture.hexagonal.domain.port.out.repository.inbox.InboxRepositoryWritePort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.cache.RedisCacheNames;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.inbox.InboxDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.inbox.InboxRedisMapper;
import java.util.Optional;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class InboxRedisWriteRepository {

  @Qualifier(MongoQualifier.INBOX_REPOSITORY_WRITE_MONGODB_ADAPTER)
  private final InboxRepositoryWritePort mongodbWritePort;

  private final InboxRedisMapper inboxRedisMapper;

  @CacheEvict(cacheNames = RedisCacheNames.INBOX_READ, allEntries = true)
  public InboxDao save(final @NonNull InboxDao inboxDao) {
    return inboxRedisMapper.toInboxDao(
        mongodbWritePort.save(inboxRedisMapper.toInbox(inboxDao)));
  }

  @CacheEvict(cacheNames = RedisCacheNames.INBOX_READ, allEntries = true)
  public Optional<InboxDao> claimPendingForProcessing(final @NonNull InboxDao inboxDao) {
    return mongodbWritePort
        .claimPendingForProcessing(inboxRedisMapper.toInbox(inboxDao))
        .map(inboxRedisMapper::toInboxDao);
  }

  @CacheEvict(cacheNames = RedisCacheNames.INBOX_READ, allEntries = true)
  public InboxDao upsertByMessageIdentity(final @NonNull InboxDao inboxDao) {
    return inboxRedisMapper.toInboxDao(
        mongodbWritePort.upsertByMessageIdentity(inboxRedisMapper.toInbox(inboxDao)));
  }
}
