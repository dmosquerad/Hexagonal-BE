package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.cache.inbox;

import com.architecture.hexagonal.domain.model.entity.inbox.Inbox;
import com.architecture.hexagonal.domain.port.out.repository.inbox.InboxRepositoryWritePort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.inbox.InboxRedisMapper;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.repository.inbox.InboxRedisWriteRepository;
import java.util.Optional;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

@Repository
@Primary
@RequiredArgsConstructor
public class InboxRepositoryWriteRedisCacheAdapterImpl implements InboxRepositoryWritePort {

  private final InboxRedisWriteRepository cacheRepository;
  private final InboxRedisMapper inboxRedisMapper;

  @Override
  public Inbox save(final @NonNull Inbox inbox) {
    return inboxRedisMapper.toInbox(
        cacheRepository.save(inboxRedisMapper.toInboxDao(inbox)));
  }

  @Override
  public Optional<Inbox> claimPendingForProcessing(final @NonNull Inbox inbox) {
    return cacheRepository
        .claimPendingForProcessing(inboxRedisMapper.toInboxDao(inbox))
        .map(inboxRedisMapper::toInbox);
  }

  @Override
  public Inbox upsertByMessageIdentity(final @NonNull Inbox inbox) {
    return inboxRedisMapper.toInbox(
        cacheRepository.upsertByMessageIdentity(inboxRedisMapper.toInboxDao(inbox)));
  }
}
