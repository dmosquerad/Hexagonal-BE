package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.cache.outbox;

import com.architecture.hexagonal.domain.databuilder.model.criteria.outbox.OutboxStatusAndAggregateCriteriaTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.entity.outbox.OutboxTestDataBuilder;
import com.architecture.hexagonal.domain.model.criteria.outbox.OutboxStatusAndAggregateCriteria;
import com.architecture.hexagonal.domain.model.entity.outbox.Outbox;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.outbox.OutboxDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.dao.outbox.OutboxDaoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.outbox.OutboxRedisMapper;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.repository.outbox.OutboxRedisReadRepository;
import java.util.List;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OutboxRepositoryReadRedisCacheAdapterImplTest {

  @Mock private OutboxRedisReadRepository cacheRepository;
  @Spy private OutboxRedisMapper outboxRedisMapper = Mappers.getMapper(OutboxRedisMapper.class);
  private OutboxRepositoryReadRedisCacheAdapterImpl adapter;

  @BeforeEach
  void setUp() {
    adapter = new OutboxRepositoryReadRedisCacheAdapterImpl(cacheRepository, outboxRedisMapper);
  }

  @Test
  void findByStatusAndAggregateTypeShouldMapCachedDaosToDomain() {
    final OutboxStatusAndAggregateCriteria criteria =
        OutboxStatusAndAggregateCriteriaTestDataBuilder.builder()
            .aggregateType(AggregateTypeVo.USER)
            .status(StatusVo.PENDING)
            .build()
            .outboxStatusAndAggregateCriteria();
    final Outbox outbox = OutboxTestDataBuilder.builder().build().outbox();
    final OutboxDao outboxDao = OutboxDaoTestDataBuilder.builder().build().outboxDao();
    final List<Outbox> expected = List.of(outbox);
    Mockito.when(cacheRepository.findByStatusAndAggregateType(criteria))
        .thenReturn(List.of(outboxDao));

    final List<Outbox> actual = adapter.findByStatusAndAggregateType(criteria);

    Assertions.assertThat(actual).usingRecursiveComparison().isEqualTo(expected);
    Mockito.verify(cacheRepository).findByStatusAndAggregateType(criteria);
    Mockito.verify(outboxRedisMapper).toOutbox(outboxDao);
  }
}
