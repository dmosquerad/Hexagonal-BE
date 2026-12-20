package com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.adapter.cache.inbox;

import com.architecture.hexagonal.domain.databuilder.model.entity.inbox.InboxTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.inbox.Inbox;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.domain.port.out.constants.MongoQualifier;
import com.architecture.hexagonal.domain.port.out.repository.inbox.InboxRepositoryReadPort;
import com.architecture.hexagonal.domain.port.out.repository.inbox.InboxRepositoryWritePort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.cache.inbox.InboxRepositoryReadRedisCacheAdapterImpl;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.cache.inbox.InboxRepositoryWriteRedisCacheAdapterImpl;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.cache.RedisCacheNames;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisIT;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisTestApplication;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.repository.inbox.InboxRedisReadRepository;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.repository.inbox.InboxRedisWriteRepository;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.assertj.core.api.Assertions;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(
    classes = {
      RedisTestApplication.class,
      InboxRedisReadRepository.class,
      InboxRepositoryReadRedisCacheAdapterImpl.class,
      InboxRepositoryWriteRedisCacheAdapterImpl.class,
      InboxRedisWriteRepository.class
    })
class InboxRepositoryWriteRedisCacheAdapterImplTestIT extends RedisIT {

  @MockitoBean(name = MongoQualifier.INBOX_REPOSITORY_READ_MONGODB_ADAPTER)
  private InboxRepositoryReadPort mongodbReadPort;

  @MockitoBean(name = MongoQualifier.INBOX_REPOSITORY_WRITE_MONGODB_ADAPTER)
  private InboxRepositoryWritePort mongodbWritePort;

  @Autowired private InboxRepositoryReadPort readAdapter;

  @Autowired private InboxRepositoryWritePort writeAdapter;

  @Autowired private InboxRedisWriteRepository writeCacheRepository;

  @Autowired private CacheManager cacheManager;

  @BeforeEach
  void clearCache() {
    cacheManager.getCache(RedisCacheNames.INBOX_READ).invalidate();
  }

  @Test
  void writeRepositoryShouldUseRedisCacheManagerAndAopProxy() {
    Assertions.assertThat(
            List.of(cacheManager instanceof RedisCacheManager, AopUtils.isAopProxy(writeCacheRepository)))
        .containsExactly(true, true);
  }

  @Test
  void saveShouldEvictInboxReadCache() {
    final Inbox inbox =
        InboxTestDataBuilder.<Object>builder().status(StatusVo.PENDING).build().inbox();
    final List<Inbox> initialResult =
        List.of(
            InboxTestDataBuilder.<Object>builder()
                .action("initial-result")
                .status(StatusVo.PENDING)
                .build()
                .inbox());
    final List<Inbox> afterSaveResult =
        List.of(
            InboxTestDataBuilder.<Object>builder()
                .action("after-save")
                .status(StatusVo.PENDING)
                .build()
                .inbox());
    Mockito.when(mongodbReadPort.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER))
        .thenReturn(initialResult, afterSaveResult);
    Mockito.when(mongodbWritePort.save(inbox)).thenReturn(inbox);

    final List<Inbox> before = readAdapter.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER);
    final Inbox saved = writeAdapter.save(inbox);
    Awaitility.await()
        .atMost(Duration.ofSeconds(5))
        .until(
            () ->
                Objects.isNull(
                    cacheManager.getCache(RedisCacheNames.INBOX_READ).get("PENDING:USER")));
    final List<Inbox> after = readAdapter.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER);
    Assertions.assertThat(List.of(before, saved, after))
        .usingRecursiveComparison()
        .isEqualTo(List.of(initialResult, inbox, afterSaveResult));

    Mockito.verify(mongodbReadPort, Mockito.times(2))
        .findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER);
    Mockito.verify(mongodbWritePort).save(inbox);
  }

  @Test
  void claimPendingForProcessingShouldEvictInboxReadCache() {
    final Inbox inbox =
        InboxTestDataBuilder.<Object>builder().status(StatusVo.PENDING).build().inbox();
    final List<Inbox> initialResult =
        List.of(
            InboxTestDataBuilder.<Object>builder()
                .action("initial-result")
                .status(StatusVo.PENDING)
                .build()
                .inbox());
    final List<Inbox> afterClaimResult =
        List.of(
            InboxTestDataBuilder.<Object>builder()
                .action("after-claim")
                .status(StatusVo.PENDING)
                .build()
                .inbox());
    Mockito.when(mongodbReadPort.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER))
        .thenReturn(initialResult, afterClaimResult);
    Mockito.when(mongodbWritePort.claimPendingForProcessing(inbox)).thenReturn(Optional.of(inbox));

    final List<Inbox> before = readAdapter.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER);
    final Optional<Inbox> claimed = writeAdapter.claimPendingForProcessing(inbox);
    Awaitility.await()
        .atMost(Duration.ofSeconds(5))
        .until(
            () ->
                Objects.isNull(
                    cacheManager.getCache(RedisCacheNames.INBOX_READ).get("PENDING:USER")));
    final List<Inbox> after = readAdapter.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER);
    Assertions.assertThat(List.of(before, claimed, after))
        .usingRecursiveComparison()
        .isEqualTo(List.of(initialResult, Optional.of(inbox), afterClaimResult));

    Mockito.verify(mongodbReadPort, Mockito.times(2))
        .findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER);
    Mockito.verify(mongodbWritePort).claimPendingForProcessing(inbox);
  }

  @Test
  void upsertByMessageIdentityShouldEvictInboxReadCache() {
    final Inbox inbox =
        InboxTestDataBuilder.<Object>builder().status(StatusVo.PENDING).build().inbox();
    final List<Inbox> initialResult =
        List.of(
            InboxTestDataBuilder.<Object>builder()
                .action("initial-result")
                .status(StatusVo.PENDING)
                .build()
                .inbox());
    final List<Inbox> afterUpsertResult =
        List.of(
            InboxTestDataBuilder.<Object>builder()
                .action("after-upsert")
                .status(StatusVo.PENDING)
                .build()
                .inbox());
    Mockito.when(mongodbReadPort.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER))
        .thenReturn(initialResult, afterUpsertResult);
    Mockito.when(mongodbWritePort.upsertByMessageIdentity(inbox)).thenReturn(inbox);

    final List<Inbox> before = readAdapter.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER);
    final Inbox saved = writeAdapter.upsertByMessageIdentity(inbox);
    Awaitility.await()
        .atMost(Duration.ofSeconds(5))
        .until(
            () ->
                Objects.isNull(
                    cacheManager.getCache(RedisCacheNames.INBOX_READ).get("PENDING:USER")));
    final List<Inbox> after = readAdapter.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER);
    Assertions.assertThat(List.of(before, saved, after))
        .usingRecursiveComparison()
        .isEqualTo(List.of(initialResult, inbox, afterUpsertResult));

    Mockito.verify(mongodbReadPort, Mockito.times(2))
        .findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER);
    Mockito.verify(mongodbWritePort).upsertByMessageIdentity(inbox);
  }
}
