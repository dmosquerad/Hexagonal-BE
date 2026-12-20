package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.cache.inbox;

import com.architecture.hexagonal.domain.databuilder.model.entity.inbox.InboxTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.inbox.Inbox;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.inbox.InboxDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.dao.inbox.InboxDaoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.inbox.InboxRedisMapper;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.repository.inbox.InboxRedisReadRepository;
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
class InboxRepositoryReadRedisCacheAdapterImplTest {

  @Mock private InboxRedisReadRepository cacheRepository;
  @Spy private InboxRedisMapper inboxRedisMapper = Mappers.getMapper(InboxRedisMapper.class);
  private InboxRepositoryReadRedisCacheAdapterImpl adapter;

  @BeforeEach
  void setUp() {
    adapter = new InboxRepositoryReadRedisCacheAdapterImpl(cacheRepository, inboxRedisMapper);
  }

  @Test
  void findByStatusAndAggregateTypeShouldMapCachedDaosToDomain() {
    final Inbox inbox = InboxTestDataBuilder.<Object>builder().build().inbox();
    final InboxDao inboxDao = InboxDaoTestDataBuilder.builder().build().inboxDao();
    final List<Inbox> expected = List.of(inbox);
    Mockito.when(
            cacheRepository.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER))
        .thenReturn(List.of(inboxDao));

    final List<Inbox> actual =
        adapter.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER);

    Assertions.assertThat(actual).usingRecursiveComparison().isEqualTo(expected);
    Mockito.verify(cacheRepository)
        .findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER);
    Mockito.verify(inboxRedisMapper).toInbox(inboxDao);
  }
}
