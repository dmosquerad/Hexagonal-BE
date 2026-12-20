package com.architecture.hexagonal.infrastructure.outbound.database.redis.repository.outbox;

import com.architecture.hexagonal.domain.databuilder.model.criteria.outbox.OutboxStatusAndAggregateCriteriaTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.entity.outbox.OutboxTestDataBuilder;
import com.architecture.hexagonal.domain.model.criteria.outbox.OutboxStatusAndAggregateCriteria;
import com.architecture.hexagonal.domain.model.entity.outbox.Outbox;
import com.architecture.hexagonal.domain.port.out.repository.outbox.OutboxRepositoryReadPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.outbox.OutboxDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.dao.outbox.OutboxDaoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.outbox.OutboxRedisMapper;
import java.util.List;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OutboxRedisReadRepositoryTest {

  @Mock private OutboxRepositoryReadPort mongodbReadPort;
  @Spy private OutboxRedisMapper outboxRedisMapper = Mappers.getMapper(OutboxRedisMapper.class);

  private OutboxRedisReadRepository repository;

  @BeforeEach
  void setUp() {
    repository = new OutboxRedisReadRepository(mongodbReadPort, outboxRedisMapper);
  }

  @Test
  void findByStatusAndAggregateTypeShouldMapMongoResultsToDaos() {
    final OutboxStatusAndAggregateCriteria criteria =
        OutboxStatusAndAggregateCriteriaTestDataBuilder.builder()
            .build()
            .outboxStatusAndAggregateCriteria();
    final Outbox outbox = OutboxTestDataBuilder.builder().build().outbox();
    final OutboxDao outboxDao = OutboxDaoTestDataBuilder.builder().build().outboxDao();
    Mockito.when(mongodbReadPort.findByStatusAndAggregateType(criteria))
        .thenReturn(List.of(outbox));

    final List<OutboxDao> actual = repository.findByStatusAndAggregateType(criteria);

    Assertions.assertThat(actual).containsExactly(outboxDao);
    final InOrder inOrder = Mockito.inOrder(mongodbReadPort, outboxRedisMapper);
    inOrder.verify(mongodbReadPort).findByStatusAndAggregateType(criteria);
    inOrder.verify(outboxRedisMapper).toOutboxDao(outbox);
  }

  @Test
  void findByStatusAndAggregateTypeShouldReturnEmptyWhenMongoReturnsNoResults() {
    final OutboxStatusAndAggregateCriteria criteria =
        OutboxStatusAndAggregateCriteriaTestDataBuilder.builder()
            .build()
            .outboxStatusAndAggregateCriteria();
    Mockito.when(mongodbReadPort.findByStatusAndAggregateType(criteria)).thenReturn(List.of());

    final List<OutboxDao> actual = repository.findByStatusAndAggregateType(criteria);

    Assertions.assertThat(actual).isEmpty();
    Mockito.verifyNoInteractions(outboxRedisMapper);
  }
}
