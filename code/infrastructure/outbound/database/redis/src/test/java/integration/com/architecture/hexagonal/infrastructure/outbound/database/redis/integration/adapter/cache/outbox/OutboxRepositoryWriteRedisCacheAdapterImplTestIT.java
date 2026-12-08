package com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.adapter.cache.outbox;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.architecture.hexagonal.domain.databuilder.model.entity.outbox.OutboxTestDataBuilder;
import com.architecture.hexagonal.domain.model.criteria.outbox.OutboxStatusAndAggregateCriteria;
import com.architecture.hexagonal.domain.model.entity.outbox.Outbox;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.domain.port.out.constants.MongoQualifier;
import com.architecture.hexagonal.domain.port.out.repository.outbox.OutboxRepositoryReadPort;
import com.architecture.hexagonal.domain.port.out.repository.outbox.OutboxRepositoryWritePort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.cache.outbox.OutboxRepositoryReadRedisCacheAdapterImpl;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.cache.outbox.OutboxRepositoryWriteRedisCacheAdapterImpl;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.cache.RedisCacheNames;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisTestApplication;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisIT;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.repository.outbox.OutboxRedisReadRepository;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.repository.outbox.OutboxRedisWriteRepository;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.aop.support.AopUtils;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(
    classes = {
      RedisTestApplication.class,
      OutboxRepositoryReadRedisCacheAdapterImpl.class,
      OutboxRepositoryWriteRedisCacheAdapterImpl.class,
      OutboxRedisReadRepository.class,
      OutboxRedisWriteRepository.class
    })
class OutboxRepositoryWriteRedisCacheAdapterImplTestIT extends RedisIT {

  @MockitoBean(name = MongoQualifier.OUTBOX_REPOSITORY_READ_MONGODB_ADAPTER)
  private OutboxRepositoryReadPort mongodbReadPort;

  @MockitoBean(name = MongoQualifier.OUTBOX_REPOSITORY_WRITE_MONGODB_ADAPTER)
  private OutboxRepositoryWritePort mongodbWritePort;

  @Autowired private OutboxRepositoryReadPort readAdapter;

  @Autowired private OutboxRepositoryWritePort writeAdapter;

  @Autowired private OutboxRedisWriteRepository writeCacheRepository;

  @Autowired private CacheManager cacheManager;

  @BeforeEach
  void clearCache() {
    cacheManager.getCache(RedisCacheNames.OUTBOX_READ).invalidate();
  }

  @Test
  void writeRepositoryShouldUseRedisCacheManagerAndAopProxy() {
    assertThat(cacheManager).isInstanceOf(RedisCacheManager.class);
    assertThat(AopUtils.isAopProxy(writeCacheRepository)).isTrue();
  }

  @Test
  void upsertByEventIdentityShouldEvictOutboxReadCache() {
    final Outbox outbox =
        OutboxTestDataBuilder.<Object>builder().status(StatusVo.PENDING).build().outbox();
    final OutboxStatusAndAggregateCriteria criteria =
        OutboxStatusAndAggregateCriteria.builder()
            .aggregateType(AggregateTypeVo.USER)
            .status(StatusVo.PENDING)
            .build();
    final List<Outbox> initialResult =
        List.of(
            OutboxTestDataBuilder.<Object>builder()
                .action("initial-result")
                .status(StatusVo.PENDING)
                .build()
                .outbox());
    final List<Outbox> afterUpsertResult =
        List.of(
            OutboxTestDataBuilder.<Object>builder()
                .action("after-upsert")
                .status(StatusVo.PENDING)
                .build()
                .outbox());
    when(mongodbReadPort.findByStatusAndAggregateType(criteria))
        .thenReturn(initialResult, afterUpsertResult);
    when(mongodbWritePort.upsertByEventIdentity(outbox)).thenReturn(outbox);

    assertThat(readAdapter.findByStatusAndAggregateType(criteria))
        .usingRecursiveComparison()
        .isEqualTo(initialResult);
    assertThat(writeAdapter.upsertByEventIdentity(outbox))
        .usingRecursiveComparison()
        .isEqualTo(outbox);
    Awaitility.await()
        .atMost(Duration.ofSeconds(5))
        .until(
            () ->
                Objects.isNull(
                    cacheManager.getCache(RedisCacheNames.OUTBOX_READ).get("USER:PENDING")));
    assertThat(readAdapter.findByStatusAndAggregateType(criteria))
        .usingRecursiveComparison()
        .isEqualTo(afterUpsertResult);

    verify(mongodbReadPort, times(2)).findByStatusAndAggregateType(criteria);
    verify(mongodbWritePort).upsertByEventIdentity(outbox);
  }

  @Test
  void claimPendingForProcessingShouldEvictOutboxReadCache() {
    final Outbox outbox =
        OutboxTestDataBuilder.<Object>builder().status(StatusVo.PENDING).build().outbox();
    final OutboxStatusAndAggregateCriteria criteria =
        OutboxStatusAndAggregateCriteria.builder()
            .aggregateType(AggregateTypeVo.USER)
            .status(StatusVo.PENDING)
            .build();
    final List<Outbox> initialResult =
        List.of(
            OutboxTestDataBuilder.<Object>builder()
                .action("initial-result")
                .status(StatusVo.PENDING)
                .build()
                .outbox());
    final List<Outbox> afterClaimResult =
        List.of(
            OutboxTestDataBuilder.<Object>builder()
                .action("after-claim")
                .status(StatusVo.PENDING)
                .build()
                .outbox());
    when(mongodbReadPort.findByStatusAndAggregateType(criteria))
        .thenReturn(initialResult, afterClaimResult);
    when(mongodbWritePort.claimPendingForProcessing(outbox)).thenReturn(Optional.of(outbox));

    assertThat(readAdapter.findByStatusAndAggregateType(criteria))
        .usingRecursiveComparison()
        .isEqualTo(initialResult);
    assertThat(writeAdapter.claimPendingForProcessing(outbox)).isEqualTo(Optional.of(outbox));
    Awaitility.await()
        .atMost(Duration.ofSeconds(5))
        .until(
            () ->
                Objects.isNull(
                    cacheManager.getCache(RedisCacheNames.OUTBOX_READ).get("USER:PENDING")));
    assertThat(readAdapter.findByStatusAndAggregateType(criteria))
        .usingRecursiveComparison()
        .isEqualTo(afterClaimResult);

    verify(mongodbReadPort, times(2)).findByStatusAndAggregateType(criteria);
    verify(mongodbWritePort).claimPendingForProcessing(outbox);
  }
}
