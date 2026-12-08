package com.architecture.hexagonal.infrastructure.outbound.database.mongodb.adapter.outbox;

import com.architecture.hexagonal.domain.model.entity.outbox.Outbox;
import com.architecture.hexagonal.domain.port.out.constants.MongoQualifier;
import com.architecture.hexagonal.domain.port.out.repository.outbox.OutboxRepositoryWritePort;
import com.architecture.hexagonal.infrastructure.outbound.database.mongodb.mapper.outbox.OutboxDaoMapper;
import com.architecture.hexagonal.infrastructure.outbound.database.mongodb.mapper.outbox.OutboxDoFromMongodbMapper;
import com.architecture.hexagonal.infrastructure.outbound.database.mongodb.repository.outbox.OutboxWriteMongodbRepository;
import java.util.Optional;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository(MongoQualifier.OUTBOX_REPOSITORY_WRITE_MONGODB_ADAPTER)
@RequiredArgsConstructor
public class OutboxRepositoryWriteMongodbAdapterImpl implements OutboxRepositoryWritePort {

  private final OutboxWriteMongodbRepository outboxWriteMongodbRepository;
  private final OutboxDoFromMongodbMapper outboxDoFromMongodbMapper;
  private final OutboxDaoMapper outboxDaoMapper;

  @Override
  public Outbox upsertByEventIdentity(final @NonNull Outbox outbox) {
    return outboxDoFromMongodbMapper.toOutbox(
        outboxWriteMongodbRepository.upsertByEventIdentity(outboxDaoMapper.toOutboxDao(outbox)));
  }

  @Override
  public Optional<Outbox> claimPendingForProcessing(final @NonNull Outbox outbox) {
    return Optional.ofNullable(
            outboxWriteMongodbRepository.claimPendingForProcessing(
                outboxDaoMapper.toOutboxDao(outbox)))
        .map(outboxDoFromMongodbMapper::toOutbox);
  }
}
