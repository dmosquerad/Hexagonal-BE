package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.cache.outbox;

import com.architecture.hexagonal.domain.databuilder.model.entity.outbox.OutboxTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.outbox.Outbox;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.outbox.OutboxDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.outbox.OutboxDaoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.outbox.OutboxRedisMapper;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.repository.outbox.OutboxRedisWriteRepository;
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
class OutboxRepositoryWriteRedisCacheAdapterImplTest {

  @Mock private OutboxRedisWriteRepository cacheRepository;
  @Spy private OutboxRedisMapper outboxRedisMapper = Mappers.getMapper(OutboxRedisMapper.class);
  private OutboxRepositoryWriteRedisCacheAdapterImpl adapter;

  @BeforeEach
  void setUp() {
    adapter = new OutboxRepositoryWriteRedisCacheAdapterImpl(cacheRepository, outboxRedisMapper);
  }

  @Test
  void upsertByEventIdentityShouldMapDaoResultToDomain() {
    final Outbox outbox = OutboxTestDataBuilder.builder().build().outbox();
    final OutboxDao outboxDao = OutboxDaoTestDataBuilder.builder().build().outboxDao();
    Mockito.when(cacheRepository.upsertByEventIdentity(outboxDao)).thenReturn(outboxDao);

    final Outbox actual = adapter.upsertByEventIdentity(outbox);

    Assertions.assertThat(actual).usingRecursiveComparison().isEqualTo(outbox);
    Mockito.verify(cacheRepository).upsertByEventIdentity(outboxDao);
    Mockito.verify(outboxRedisMapper).toOutboxDao(outbox);
    Mockito.verify(outboxRedisMapper).toOutbox(outboxDao);
  }

  @Test
  void claimPendingForProcessingShouldMapDaoResultToDomain() {
    final Outbox outbox = OutboxTestDataBuilder.builder().build().outbox();
    final OutboxDao outboxDao = OutboxDaoTestDataBuilder.builder().build().outboxDao();
    Mockito.when(cacheRepository.claimPendingForProcessing(outboxDao))
        .thenReturn(Optional.of(outboxDao));

    final Optional<Outbox> actual = adapter.claimPendingForProcessing(outbox);

    Assertions.assertThat(actual)
        .hasValueSatisfying(
            result -> Assertions.assertThat(result).usingRecursiveComparison().isEqualTo(outbox));
    Mockito.verify(cacheRepository).claimPendingForProcessing(outboxDao);
    Mockito.verify(outboxRedisMapper).toOutboxDao(outbox);
    Mockito.verify(outboxRedisMapper).toOutbox(outboxDao);
  }
}
