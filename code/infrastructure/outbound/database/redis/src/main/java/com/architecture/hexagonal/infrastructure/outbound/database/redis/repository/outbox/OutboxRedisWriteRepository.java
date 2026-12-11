package com.architecture.hexagonal.infrastructure.outbound.database.redis.repository.outbox;

import com.architecture.hexagonal.domain.port.out.constants.MongoQualifier;
import com.architecture.hexagonal.domain.port.out.repository.outbox.OutboxRepositoryWritePort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.cache.RedisCacheNames;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.outbox.OutboxDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.outbox.OutboxRedisMapper;
import java.util.Optional;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class OutboxRedisWriteRepository {

  @Qualifier(MongoQualifier.OUTBOX_REPOSITORY_WRITE_MONGODB_ADAPTER)
  private final OutboxRepositoryWritePort mongodbWritePort;

  private final OutboxRedisMapper outboxRedisMapper;

  @CacheEvict(cacheNames = RedisCacheNames.OUTBOX_READ, allEntries = true)
  public OutboxDao upsertByEventIdentity(final @NonNull OutboxDao outboxDao) {
    return outboxRedisMapper.toOutboxDao(
        mongodbWritePort.upsertByEventIdentity(outboxRedisMapper.toOutbox(outboxDao)));
  }

  @CacheEvict(cacheNames = RedisCacheNames.OUTBOX_READ, allEntries = true)
  public Optional<OutboxDao> claimPendingForProcessing(final @NonNull OutboxDao outboxDao) {
    return mongodbWritePort
        .claimPendingForProcessing(outboxRedisMapper.toOutbox(outboxDao))
        .map(outboxRedisMapper::toOutboxDao);
  }
}
