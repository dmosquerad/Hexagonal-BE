package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.cache.inbox;

import com.architecture.hexagonal.domain.databuilder.model.entity.inbox.InboxTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.inbox.Inbox;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.inbox.InboxDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.inbox.InboxDaoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.inbox.InboxRedisMapper;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.repository.inbox.InboxRedisWriteRepository;
import java.util.Optional;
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
class InboxRepositoryWriteRedisCacheAdapterImplTest {

  @Mock private InboxRedisWriteRepository cacheRepository;
  @Spy private InboxRedisMapper inboxRedisMapper = Mappers.getMapper(InboxRedisMapper.class);
  private InboxRepositoryWriteRedisCacheAdapterImpl adapter;

  @BeforeEach
  void setUp() {
    adapter = new InboxRepositoryWriteRedisCacheAdapterImpl(cacheRepository, inboxRedisMapper);
  }

  @Test
  void saveShouldMapDaoResultToDomain() {
    final Inbox inbox = InboxTestDataBuilder.<Object>builder().build().inbox();
    final InboxDao inboxDao = InboxDaoTestDataBuilder.builder().build().inboxDao();
    Mockito.when(cacheRepository.save(inboxDao)).thenReturn(inboxDao);

    final Inbox actual = adapter.save(inbox);

    Assertions.assertThat(actual).usingRecursiveComparison().isEqualTo(inbox);
    Mockito.verify(cacheRepository).save(inboxDao);
    Mockito.verify(inboxRedisMapper).toInboxDao(inbox);
    Mockito.verify(inboxRedisMapper).toInbox(inboxDao);
  }

  @Test
  void claimPendingForProcessingShouldMapDaoResultToDomain() {
    final Inbox inbox = InboxTestDataBuilder.<Object>builder().build().inbox();
    final InboxDao inboxDao = InboxDaoTestDataBuilder.builder().build().inboxDao();
    Mockito.when(cacheRepository.claimPendingForProcessing(inboxDao))
        .thenReturn(Optional.of(inboxDao));

    final Optional<Inbox> actual = adapter.claimPendingForProcessing(inbox);

    Assertions.assertThat(actual)
        .hasValueSatisfying(
            result -> Assertions.assertThat(result).usingRecursiveComparison().isEqualTo(inbox));
    Mockito.verify(cacheRepository).claimPendingForProcessing(inboxDao);
    Mockito.verify(inboxRedisMapper).toInboxDao(inbox);
    Mockito.verify(inboxRedisMapper).toInbox(inboxDao);
  }

  @Test
  void upsertByMessageIdentityShouldMapDaoResultToDomain() {
    final Inbox inbox = InboxTestDataBuilder.<Object>builder().build().inbox();
    final InboxDao inboxDao = InboxDaoTestDataBuilder.builder().build().inboxDao();
    Mockito.when(cacheRepository.upsertByMessageIdentity(inboxDao)).thenReturn(inboxDao);

    final Inbox actual = adapter.upsertByMessageIdentity(inbox);

    Assertions.assertThat(actual).usingRecursiveComparison().isEqualTo(inbox);
    Mockito.verify(cacheRepository).upsertByMessageIdentity(inboxDao);
    Mockito.verify(inboxRedisMapper).toInboxDao(inbox);
    Mockito.verify(inboxRedisMapper).toInbox(inboxDao);
  }
}
