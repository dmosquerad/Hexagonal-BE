package com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.adapter.cache.outbox;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.architecture.hexagonal.domain.databuilder.model.entity.outbox.OutboxTestDataBuilder;
import com.architecture.hexagonal.domain.model.criteria.outbox.OutboxStatusAndAggregateCriteria;
import com.architecture.hexagonal.domain.model.entity.outbox.Outbox;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.domain.port.out.constants.MongoQualifier;
import com.architecture.hexagonal.domain.port.out.repository.outbox.OutboxRepositoryReadPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.cache.outbox.OutboxRepositoryReadRedisCacheAdapterImpl;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.cache.RedisCacheNames;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.outbox.OutboxDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisTestApplication;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisIT;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.repository.outbox.OutboxRedisReadRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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
        OutboxStatusAndAggregateCriteria.builder()
            .aggregateType(AggregateTypeVo.USER)
            .status(StatusVo.PENDING)
            .build();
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
    when(mongodbReadPort.findByStatusAndAggregateType(pendingCriteria))
        .thenReturn(pendingResult, uncachedResult);

    assertThat(adapter.findByStatusAndAggregateType(pendingCriteria))
        .usingRecursiveComparison()
        .isEqualTo(pendingResult);
    assertThat(
            cacheManager
                .getCache(RedisCacheNames.OUTBOX_READ)
                .get("USER:PENDING")
                .get())
        .isInstanceOf(List.class)
        .asList()
        .hasSize(1)
        .first()
        .isInstanceOf(OutboxDao.class);
    assertThat(adapter.findByStatusAndAggregateType(pendingCriteria))
        .usingRecursiveComparison()
        .isEqualTo(pendingResult);

    verify(mongodbReadPort).findByStatusAndAggregateType(pendingCriteria);
  }

  @Test
  void findByStatusAndAggregateTypeShouldCacheEmptyResults() {
    final OutboxStatusAndAggregateCriteria criteria =
        OutboxStatusAndAggregateCriteria.builder()
            .aggregateType(AggregateTypeVo.USER)
            .status(StatusVo.PENDING)
            .build();
    when(mongodbReadPort.findByStatusAndAggregateType(criteria)).thenReturn(List.of());

    assertThat(adapter.findByStatusAndAggregateType(criteria)).isEmpty();
    assertThat(adapter.findByStatusAndAggregateType(criteria)).isEmpty();

    verify(mongodbReadPort).findByStatusAndAggregateType(criteria);
  }

  @Test
  void findByStatusAndAggregateTypeShouldKeepResultsForDifferentCacheKeysSeparate() {
    final OutboxStatusAndAggregateCriteria pendingCriteria =
        OutboxStatusAndAggregateCriteria.builder()
            .aggregateType(AggregateTypeVo.USER)
            .status(StatusVo.PENDING)
            .build();
    final OutboxStatusAndAggregateCriteria processedCriteria =
        OutboxStatusAndAggregateCriteria.builder()
            .aggregateType(AggregateTypeVo.USER)
            .status(StatusVo.PROCESSED)
            .build();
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
    when(mongodbReadPort.findByStatusAndAggregateType(pendingCriteria)).thenReturn(pendingResult);
    when(mongodbReadPort.findByStatusAndAggregateType(processedCriteria))
        .thenReturn(processedResult);

    assertThat(adapter.findByStatusAndAggregateType(pendingCriteria))
        .usingRecursiveComparison()
        .isEqualTo(pendingResult);
    assertThat(adapter.findByStatusAndAggregateType(processedCriteria))
        .usingRecursiveComparison()
        .isEqualTo(processedResult);

    verify(mongodbReadPort).findByStatusAndAggregateType(pendingCriteria);
    verify(mongodbReadPort).findByStatusAndAggregateType(processedCriteria);
  }
}
