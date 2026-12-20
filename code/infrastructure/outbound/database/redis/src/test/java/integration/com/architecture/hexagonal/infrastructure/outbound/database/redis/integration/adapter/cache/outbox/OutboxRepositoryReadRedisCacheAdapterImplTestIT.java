package com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.adapter.cache.outbox;

import com.architecture.hexagonal.domain.databuilder.model.criteria.outbox.OutboxStatusAndAggregateCriteriaTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.entity.outbox.OutboxTestDataBuilder;
import com.architecture.hexagonal.domain.model.criteria.outbox.OutboxStatusAndAggregateCriteria;
import com.architecture.hexagonal.domain.model.entity.outbox.Outbox;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.domain.port.out.constants.MongoQualifier;
import com.architecture.hexagonal.domain.port.out.repository.outbox.OutboxRepositoryReadPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.cache.outbox.OutboxRepositoryReadRedisCacheAdapterImpl;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.cache.RedisCacheNames;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.outbox.OutboxDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisIT;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisTestApplication;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.repository.outbox.OutboxRedisReadRepository;
import java.util.List;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(
    classes = {
      RedisTestApplication.class,
      OutboxRepositoryReadRedisCacheAdapterImpl.class,
      OutboxRedisReadRepository.class
    })
class OutboxRepositoryReadRedisCacheAdapterImplTestIT extends RedisIT {

  @MockitoBean(name = MongoQualifier.OUTBOX_REPOSITORY_READ_MONGODB_ADAPTER)
  private OutboxRepositoryReadPort mongodbReadPort;

  @Autowired private OutboxRepositoryReadPort adapter;

  @Autowired private CacheManager cacheManager;

  @BeforeEach
  void clearCache() {
    cacheManager.getCache(RedisCacheNames.OUTBOX_READ).invalidate();
  }

  @Test
  void findByStatusAndAggregateTypeShouldReuseCachedResultForTheSameCacheKey() {
    final OutboxStatusAndAggregateCriteria pendingCriteria =
        OutboxStatusAndAggregateCriteriaTestDataBuilder.builder()
            .aggregateType(AggregateTypeVo.USER)
            .status(StatusVo.PENDING)
            .build()
            .outboxStatusAndAggregateCriteria();
    final List<Outbox> pendingResult =
        List.of(
            OutboxTestDataBuilder.<Object>builder()
                .action("pending-result")
                .status(StatusVo.PENDING)
                .build()
                .outbox());
    final List<Outbox> uncachedResult =
        List.of(
            OutboxTestDataBuilder.<Object>builder()
                .action("uncached-result")
                .status(StatusVo.PENDING)
                .build()
                .outbox());
    Mockito.when(mongodbReadPort.findByStatusAndAggregateType(pendingCriteria))
        .thenReturn(pendingResult, uncachedResult);

    final List<Outbox> first = adapter.findByStatusAndAggregateType(pendingCriteria);
    final Object cached = cacheManager.getCache(RedisCacheNames.OUTBOX_READ).get("USER:PENDING").get();
    final boolean containsDao =
        cached instanceof List<?> values && values.size() == 1 && values.getFirst() instanceof OutboxDao;
    final List<Outbox> second = adapter.findByStatusAndAggregateType(pendingCriteria);
    Assertions.assertThat(List.of(first, containsDao, second))
        .usingRecursiveComparison()
        .isEqualTo(List.of(pendingResult, true, pendingResult));

    Mockito.verify(mongodbReadPort).findByStatusAndAggregateType(pendingCriteria);
  }

  @Test
  void findByStatusAndAggregateTypeShouldCacheEmptyResults() {
    final OutboxStatusAndAggregateCriteria criteria =
        OutboxStatusAndAggregateCriteriaTestDataBuilder.builder()
            .aggregateType(AggregateTypeVo.USER)
            .status(StatusVo.PENDING)
            .build()
            .outboxStatusAndAggregateCriteria();
    Mockito.when(mongodbReadPort.findByStatusAndAggregateType(criteria)).thenReturn(List.of());

    Assertions.assertThat(
            List.of(
                adapter.findByStatusAndAggregateType(criteria),
                adapter.findByStatusAndAggregateType(criteria)))
        .containsExactly(List.of(), List.of());

    Mockito.verify(mongodbReadPort).findByStatusAndAggregateType(criteria);
  }

  @Test
  void findByStatusAndAggregateTypeShouldKeepResultsForDifferentCacheKeysSeparate() {
    final OutboxStatusAndAggregateCriteria pendingCriteria =
        OutboxStatusAndAggregateCriteriaTestDataBuilder.builder()
            .aggregateType(AggregateTypeVo.USER)
            .status(StatusVo.PENDING)
            .build()
            .outboxStatusAndAggregateCriteria();
    final OutboxStatusAndAggregateCriteria processedCriteria =
        OutboxStatusAndAggregateCriteriaTestDataBuilder.builder()
            .aggregateType(AggregateTypeVo.USER)
            .status(StatusVo.PROCESSED)
            .build()
            .outboxStatusAndAggregateCriteria();
    final List<Outbox> pendingResult =
        List.of(
            OutboxTestDataBuilder.<Object>builder()
                .action("pending-result")
                .status(StatusVo.PENDING)
                .build()
                .outbox());
    final List<Outbox> processedResult =
        List.of(
            OutboxTestDataBuilder.<Object>builder()
                .action("processed-result")
                .status(StatusVo.PROCESSED)
                .build()
                .outbox());
    Mockito.when(mongodbReadPort.findByStatusAndAggregateType(pendingCriteria)).thenReturn(pendingResult);
    Mockito.when(mongodbReadPort.findByStatusAndAggregateType(processedCriteria))
        .thenReturn(processedResult);

    Assertions.assertThat(
            List.of(
                adapter.findByStatusAndAggregateType(pendingCriteria),
                adapter.findByStatusAndAggregateType(processedCriteria)))
        .usingRecursiveComparison()
        .isEqualTo(List.of(pendingResult, processedResult));

    Mockito.verify(mongodbReadPort).findByStatusAndAggregateType(pendingCriteria);
    Mockito.verify(mongodbReadPort).findByStatusAndAggregateType(processedCriteria);
  }
}
