package com.architecture.hexagonal.infrastructure.outbound.database.redis.repository.inbox;

import com.architecture.hexagonal.domain.databuilder.model.entity.inbox.InboxTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.inbox.Inbox;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.domain.port.out.repository.inbox.InboxRepositoryReadPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.inbox.InboxDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.dao.inbox.InboxDaoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.inbox.InboxRedisMapper;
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
class InboxRedisReadRepositoryTest {

  @Mock private InboxRepositoryReadPort mongodbReadPort;
  @Spy private InboxRedisMapper inboxRedisMapper = Mappers.getMapper(InboxRedisMapper.class);

  private InboxRedisReadRepository repository;

  @BeforeEach
  void setUp() {
    repository = new InboxRedisReadRepository(mongodbReadPort, inboxRedisMapper);
  }

  @Test
  void findByStatusAndAggregateTypeShouldMapMongoResultsToDaos() {
    final Inbox inbox = InboxTestDataBuilder.<Object>builder().build().inbox();
    final InboxDao inboxDao = InboxDaoTestDataBuilder.builder().build().inboxDao();
    Mockito.when(
            mongodbReadPort.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER))
        .thenReturn(List.of(inbox));

    final List<InboxDao> actual =
        repository.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER);

    Assertions.assertThat(actual).containsExactly(inboxDao);
    final InOrder inOrder = Mockito.inOrder(mongodbReadPort, inboxRedisMapper);
    inOrder
        .verify(mongodbReadPort)
        .findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER);
    inOrder.verify(inboxRedisMapper).toInboxDao(inbox);
  }

  @Test
  void findByStatusAndAggregateTypeShouldReturnEmptyWhenMongoReturnsNoResults() {
    Mockito.when(
            mongodbReadPort.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER))
        .thenReturn(List.of());

    final List<InboxDao> actual =
        repository.findByStatusAndAggregateType(StatusVo.PENDING, AggregateTypeVo.USER);

    Assertions.assertThat(actual).isEmpty();
    Mockito.verifyNoInteractions(inboxRedisMapper);
  }
}
