package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.cache.outbox;

import com.architecture.hexagonal.domain.model.entity.outbox.Outbox;
import com.architecture.hexagonal.domain.port.out.repository.outbox.OutboxRepositoryWritePort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.outbox.OutboxRedisMapper;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.repository.outbox.OutboxRedisWriteRepository;
import java.util.Optional;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

@Repository
@Primary
@RequiredArgsConstructor
public class OutboxRepositoryWriteRedisCacheAdapterImpl implements OutboxRepositoryWritePort {

  private final OutboxRedisWriteRepository cacheRepository;
  private final OutboxRedisMapper outboxRedisMapper;

  @Override
  public Outbox upsertByEventIdentity(final @NonNull Outbox outbox) {
    return outboxRedisMapper.toOutbox(
        cacheRepository.upsertByEventIdentity(outboxRedisMapper.toOutboxDao(outbox)));
  }

  @Override
  public Optional<Outbox> claimPendingForProcessing(final @NonNull Outbox outbox) {
    return cacheRepository
        .claimPendingForProcessing(outboxRedisMapper.toOutboxDao(outbox))
        .map(outboxRedisMapper::toOutbox);
  }
}
