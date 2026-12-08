package com.architecture.hexagonal.infrastructure.outbound.database.mongodb.adapter.outbox;

import com.architecture.hexagonal.domain.model.criteria.outbox.OutboxStatusAndAggregateCriteria;
import com.architecture.hexagonal.domain.model.entity.outbox.Outbox;
import com.architecture.hexagonal.domain.port.out.constants.MongoQualifier;
import com.architecture.hexagonal.domain.port.out.repository.outbox.OutboxRepositoryReadPort;
import com.architecture.hexagonal.infrastructure.outbound.database.mongodb.mapper.outbox.OutboxDoFromMongodbMapper;
import com.architecture.hexagonal.infrastructure.outbound.database.mongodb.repository.outbox.OutboxReadMongodbRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository(MongoQualifier.OUTBOX_REPOSITORY_READ_MONGODB_ADAPTER)
@RequiredArgsConstructor
public class OutboxRepositoryReadMongodbAdapterImpl implements OutboxRepositoryReadPort {

  private final OutboxReadMongodbRepository outboxReadMongodbRepository;
  private final OutboxDoFromMongodbMapper outboxDoFromMongodbMapper;

  @Override
  public List<Outbox> findByStatusAndAggregateType(
      final OutboxStatusAndAggregateCriteria outboxStatusAndAggregateCriteria) {
    return outboxReadMongodbRepository
        .findByStatusAndAggregateTypeOrderByCreatedAtAsc(
            outboxStatusAndAggregateCriteria.status(),
            outboxStatusAndAggregateCriteria.aggregateType())
        .stream()
        .map(outboxDoFromMongodbMapper::toOutbox)
        .toList();
  }
}
