package com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.adapter.cache.inbox;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.architecture.hexagonal.domain.databuilder.model.entity.inbox.InboxTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.inbox.Inbox;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.PayloadVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.domain.port.out.constants.MongoQualifier;
import com.architecture.hexagonal.domain.port.out.repository.inbox.InboxRepositoryReadPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.cache.inbox.InboxRepositoryReadRedisCacheAdapterImpl;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.cache.RedisCacheNames;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.inbox.InboxDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisTestApplication;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.integration.config.RedisIT;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.repository.inbox.InboxRedisReadRepository;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.boot.test.context.SpringBootTest;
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
            inbox.toBuilder()
                .action("pending-result")
                .status(StatusVo.PENDING)
                .payload(new PayloadVo(inbox.payload().messageHeader(), Map.of("userId", "123")))
                .processedAt(null)
                .build());
    final List<Inbox> uncachedResult =
        List.of(
            InboxTestDataBuilder.<Object>builder()
                .action("uncached-result")
                .status(StatusVo.PENDING)
                .build()
                .inbox());
    when(mongodbReadPort.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER))
        .thenReturn(pendingResult, uncachedResult);

    assertThat(adapter.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER))
        .usingRecursiveComparison()
        .isEqualTo(pendingResult);
    assertThat(cacheManager.getCache(RedisCacheNames.INBOX_READ).get("PENDING:USER").get())
        .isInstanceOf(List.class)
        .asList()
        .hasSize(1)
        .first()
        .isInstanceOf(InboxDao.class);
    assertThat(adapter.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER))
        .usingRecursiveComparison()
        .isEqualTo(pendingResult);

    verify(mongodbReadPort)
        .findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER);
  }

  @Test
  void findByStatusAndAggregateTypeShouldCacheEmptyResults() {
    when(mongodbReadPort.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER))
        .thenReturn(List.of());

    assertThat(adapter.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER))
        .isEmpty();
    assertThat(adapter.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER))
        .isEmpty();
    verify(mongodbReadPort)
        .findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER);
  }

  @Test
  void findByStatusAndAggregateTypeShouldSurfaceNonSerializablePayload() {
    final Inbox inbox = InboxTestDataBuilder.<Object>builder().build().inbox();
    final Inbox invalid =
        inbox.toBuilder()
            .payload(new PayloadVo(inbox.payload().messageHeader(), new Object()))
            .build();
    when(mongodbReadPort.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER))
        .thenReturn(List.of(invalid));

    assertThatThrownBy(
            () -> adapter.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER))
        .isInstanceOf(SerializationException.class)
        .hasRootCauseInstanceOf(java.io.NotSerializableException.class);
    assertThat(cacheManager.getCache(RedisCacheNames.INBOX_READ).get("PENDING:USER")).isNull();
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
    when(mongodbReadPort.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER))
        .thenReturn(pendingResult);
    when(mongodbReadPort.findByStatusAndAggregateType(StatusVo.PROCESSED, AggregateTypeVo.USER))
        .thenReturn(processedResult);

    assertThat(adapter.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER))
        .usingRecursiveComparison()
        .isEqualTo(pendingResult);
    assertThat(adapter.findByStatusAndAggregateType(StatusVo.PROCESSED, AggregateTypeVo.USER))
        .usingRecursiveComparison()
        .isEqualTo(processedResult);

    verify(mongodbReadPort)
        .findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER);
    verify(mongodbReadPort)
        .findByStatusAndAggregateType(StatusVo.PROCESSED, AggregateTypeVo.USER);
  }
}
