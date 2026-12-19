package com.architecture.hexagonal.infrastructure.outbound.database.redis.repository.inbox;

import com.architecture.hexagonal.domain.databuilder.model.entity.inbox.InboxTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.inbox.Inbox;
import com.architecture.hexagonal.domain.port.out.repository.inbox.InboxRepositoryWritePort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.inbox.InboxDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.inbox.InboxDaoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.inbox.InboxRedisMapper;
import java.util.Optional;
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
class InboxRedisWriteRepositoryTest {

  @Mock private InboxRepositoryWritePort mongodbWritePort;
  @Spy private InboxRedisMapper inboxRedisMapper = Mappers.getMapper(InboxRedisMapper.class);

  private InboxRedisWriteRepository repository;

  @BeforeEach
  void setUp() {
    repository = new InboxRedisWriteRepository(mongodbWritePort, inboxRedisMapper);
  }

  @Test
  void saveShouldMapDaoToDomainAndMapMongoResultBackToDao() {
    final InboxDao inputDao = InboxDaoTestDataBuilder.builder().build().inboxDao();
    final Inbox inputInbox = InboxTestDataBuilder.<Object>builder().build().inbox();
    final Inbox savedInbox = InboxTestDataBuilder.<Object>builder().action("saved").build().inbox();
    final InboxDao resultDao = InboxDaoTestDataBuilder.builder().action("saved").build().inboxDao();
    Mockito.when(mongodbWritePort.save(inputInbox)).thenReturn(savedInbox);

    final InboxDao actual = repository.save(inputDao);

    Assertions.assertThat(actual).usingRecursiveComparison().isEqualTo(resultDao);
    final InOrder inOrder = Mockito.inOrder(inboxRedisMapper, mongodbWritePort);
    inOrder.verify(inboxRedisMapper).toInbox(inputDao);
    inOrder.verify(mongodbWritePort).save(inputInbox);
    inOrder.verify(inboxRedisMapper).toInboxDao(savedInbox);
  }

  @Test
  void claimPendingForProcessingShouldMapPresentMongoResultBackToDao() {
    final InboxDao inputDao = InboxDaoTestDataBuilder.builder().build().inboxDao();
    final Inbox inputInbox = InboxTestDataBuilder.<Object>builder().build().inbox();
    final Inbox claimedInbox =
        InboxTestDataBuilder.<Object>builder().action("claimed").build().inbox();
    final InboxDao resultDao =
        InboxDaoTestDataBuilder.builder().action("claimed").build().inboxDao();
    Mockito.when(mongodbWritePort.claimPendingForProcessing(inputInbox))
        .thenReturn(Optional.of(claimedInbox));

    final Optional<InboxDao> actual = repository.claimPendingForProcessing(inputDao);

    Assertions.assertThat(actual)
        .hasValueSatisfying(
            result ->
                Assertions.assertThat(result).usingRecursiveComparison().isEqualTo(resultDao));
    final InOrder inOrder = Mockito.inOrder(inboxRedisMapper, mongodbWritePort);
    inOrder.verify(inboxRedisMapper).toInbox(inputDao);
    inOrder.verify(mongodbWritePort).claimPendingForProcessing(inputInbox);
    inOrder.verify(inboxRedisMapper).toInboxDao(claimedInbox);
  }

  @Test
  void claimPendingForProcessingShouldReturnEmptyWhenMongoReturnsEmpty() {
    final InboxDao inputDao = InboxDaoTestDataBuilder.builder().build().inboxDao();
    final Inbox inputInbox = InboxTestDataBuilder.<Object>builder().build().inbox();
    Mockito.when(mongodbWritePort.claimPendingForProcessing(inputInbox))
        .thenReturn(Optional.empty());

    final Optional<InboxDao> actual = repository.claimPendingForProcessing(inputDao);

    Assertions.assertThat(actual).isEmpty();
    final InOrder inOrder = Mockito.inOrder(inboxRedisMapper, mongodbWritePort);
    inOrder.verify(inboxRedisMapper).toInbox(inputDao);
    inOrder.verify(mongodbWritePort).claimPendingForProcessing(inputInbox);
    Mockito.verify(inboxRedisMapper, Mockito.never()).toInboxDao(Mockito.any());
  }

  @Test
  void upsertByMessageIdentityShouldMapDaoToDomainAndMapMongoResultBackToDao() {
    final InboxDao inputDao = InboxDaoTestDataBuilder.builder().build().inboxDao();
    final Inbox inputInbox = InboxTestDataBuilder.<Object>builder().build().inbox();
    final Inbox savedInbox =
        InboxTestDataBuilder.<Object>builder().action("upserted").build().inbox();
    final InboxDao resultDao =
        InboxDaoTestDataBuilder.builder().action("upserted").build().inboxDao();
    Mockito.when(mongodbWritePort.upsertByMessageIdentity(inputInbox)).thenReturn(savedInbox);

    final InboxDao actual = repository.upsertByMessageIdentity(inputDao);

    Assertions.assertThat(actual).usingRecursiveComparison().isEqualTo(resultDao);
    final InOrder inOrder = Mockito.inOrder(inboxRedisMapper, mongodbWritePort);
    inOrder.verify(inboxRedisMapper).toInbox(inputDao);
    inOrder.verify(mongodbWritePort).upsertByMessageIdentity(inputInbox);
    inOrder.verify(inboxRedisMapper).toInboxDao(savedInbox);
  }
}
