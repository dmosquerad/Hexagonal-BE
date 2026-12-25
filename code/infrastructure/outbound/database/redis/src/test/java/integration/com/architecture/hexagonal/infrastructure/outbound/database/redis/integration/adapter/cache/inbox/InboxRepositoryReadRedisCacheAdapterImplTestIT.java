package com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.adapter.cache.inbox;

import com.architecture.hexagonal.domain.databuilder.model.entity.inbox.InboxTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.payload.PayloadVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.inbox.Inbox;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.domain.port.out.constants.MongoQualifier;
import com.architecture.hexagonal.domain.port.out.repository.inbox.InboxRepositoryReadPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.cache.inbox.InboxRepositoryReadRedisCacheAdapterImpl;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.cache.RedisCacheNames;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.inbox.InboxDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisIT;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisTestApplication;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.repository.inbox.InboxRedisReadRepository;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.awaitility.Awaitility;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.data.redis.serializer.SerializationException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(
    classes = {
      RedisTestApplication.class,
      InboxRepositoryReadRedisCacheAdapterImpl.class,
      InboxRedisReadRepository.class
    })
class InboxRepositoryReadRedisCacheAdapterImplTestIT extends RedisIT {

  @MockitoBean(name = MongoQualifier.INBOX_REPOSITORY_READ_MONGODB_ADAPTER)
  private InboxRepositoryReadPort mongodbReadPort;

  @Autowired private InboxRepositoryReadPort adapter;

  @Autowired private CacheManager cacheManager;

  @BeforeEach
  void clearCache() {
    cacheManager.getCache(RedisCacheNames.INBOX_READ).invalidate();
  }

  @Test
  void findByStatusAndAggregateTypeShouldReuseCachedResultForTheSameCacheKey() {
    final Inbox inbox = InboxTestDataBuilder.<Object>builder().build().inbox();
    final List<Inbox> pendingResult =
        List.of(
            InboxTestDataBuilder.<Object>builder()
                .action("pending-result")
                .status(StatusVo.PENDING)
                .payload(
                    PayloadVoTestDataBuilder.<Object>builder()
                        .messageHeaderVo(inbox.payload().messageHeader())
                        .data(Map.of("userId", "123"))
                        .build()
                        .payloadVo())
                .processedAt(null)
                .build()
                .inbox());
    final List<Inbox> uncachedResult =
        List.of(
            InboxTestDataBuilder.<Object>builder()
                .action("uncached-result")
                .status(StatusVo.PENDING)
                .build()
                .inbox());
    Mockito.when(mongodbReadPort.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER))
        .thenReturn(pendingResult, uncachedResult);

    final List<Inbox> first = adapter.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER);
    Awaitility.await()
        .atMost(Duration.ofSeconds(5))
        .until(
            () ->
                Objects.nonNull(
                    cacheManager.getCache(RedisCacheNames.INBOX_READ).get("PENDING:USER")));
    final Object cached = cacheManager.getCache(RedisCacheNames.INBOX_READ).get("PENDING:USER").get();
    final boolean containsDao =
        cached instanceof List<?> values && values.size() == 1 && values.getFirst() instanceof InboxDao;
    final List<Inbox> second = adapter.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER);
    Assertions.assertThat(List.of(first, containsDao, second))
        .usingRecursiveComparison()
        .isEqualTo(List.of(pendingResult, true, pendingResult));

    Mockito.verify(mongodbReadPort)
        .findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER);
  }

  @Test
  void findByStatusAndAggregateTypeShouldCacheEmptyResults() {
    Mockito.when(mongodbReadPort.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER))
        .thenReturn(List.of());

    final List<Inbox> first = adapter.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER);
    Awaitility.await()
        .atMost(Duration.ofSeconds(5))
        .until(
            () ->
                Objects.nonNull(
                    cacheManager.getCache(RedisCacheNames.INBOX_READ).get("PENDING:USER")));
    final List<Inbox> second = adapter.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER);

    Assertions.assertThat(List.of(first, second)).containsExactly(List.of(), List.of());
    Mockito.verify(mongodbReadPort)
        .findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER);
  }

  @Test
  void findByStatusAndAggregateTypeShouldSurfaceNonSerializablePayload() {
    final Inbox inbox = InboxTestDataBuilder.<Object>builder().build().inbox();
    final Inbox invalid =
        InboxTestDataBuilder.<Object>builder()
            .payload(
                PayloadVoTestDataBuilder.<Object>builder()
                    .messageHeaderVo(inbox.payload().messageHeader())
                    .data(new Object())
                    .build()
                    .payloadVo())
            .build()
            .inbox();
    Mockito.when(mongodbReadPort.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER))
        .thenReturn(List.of(invalid));

    final Throwable failure =
        Assertions.catchThrowable(
            () -> adapter.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER));
    Assertions.assertThat(
            List.of(
                failure instanceof SerializationException,
                Objects.nonNull(failure)
                    && NestedExceptionUtils.getMostSpecificCause(failure)
                        instanceof java.io.NotSerializableException,
                Objects.isNull(
                    cacheManager.getCache(RedisCacheNames.INBOX_READ).get("PENDING:USER"))))
        .containsExactly(true, true, true);
  }

  @Test
  void findByStatusAndAggregateTypeShouldKeepResultsForDifferentCacheKeysSeparate() {
    final List<Inbox> pendingResult =
        List.of(
            InboxTestDataBuilder.<Object>builder()
                .action("pending-result")
                .status(StatusVo.PENDING)
                .build()
                .inbox());
    final List<Inbox> processedResult =
        List.of(
            InboxTestDataBuilder.<Object>builder()
                .action("processed-result")
                .status(StatusVo.PROCESSED)
                .build()
                .inbox());
    Mockito.when(mongodbReadPort.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER))
        .thenReturn(pendingResult);
    Mockito.when(mongodbReadPort.findByStatusAndAggregateType(StatusVo.PROCESSED, AggregateTypeVo.USER))
        .thenReturn(processedResult);

    Assertions.assertThat(
            List.of(
                adapter.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER),
                adapter.findByStatusAndAggregateType(StatusVo.PROCESSED, AggregateTypeVo.USER)))
        .usingRecursiveComparison()
        .isEqualTo(List.of(pendingResult, processedResult));

    Mockito.verify(mongodbReadPort)
        .findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER);
    Mockito.verify(mongodbReadPort)
        .findByStatusAndAggregateType(StatusVo.PROCESSED, AggregateTypeVo.USER);
  }
}
