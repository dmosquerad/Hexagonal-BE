package com.architecture.hexagonal.infrastructure.outbound.database.redis.repository.outbox;

import com.architecture.hexagonal.domain.databuilder.model.entity.outbox.OutboxTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.outbox.Outbox;
import com.architecture.hexagonal.domain.port.out.repository.outbox.OutboxRepositoryWritePort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.outbox.OutboxDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.outbox.OutboxDaoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.outbox.OutboxRedisMapper;
import java.util.Optional;
import org.mapstruct.factory.Mappers;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OutboxRedisWriteRepositoryTest {

  @Mock private OutboxRepositoryWritePort mongodbWritePort;
  @Spy private OutboxRedisMapper outboxRedisMapper = Mappers.getMapper(OutboxRedisMapper.class);

  private OutboxRedisWriteRepository repository;

  @BeforeEach
  void setUp() {
    repository = new OutboxRedisWriteRepository(mongodbWritePort, outboxRedisMapper);
  }

  @Test
  void upsertByEventIdentityShouldMapDaoToDomainAndMapMongoResultBackToDao() {
    final OutboxDao inputDao = OutboxDaoTestDataBuilder.builder().build().outboxDao();
    final Outbox inputOutbox = OutboxTestDataBuilder.builder().build().outbox();
    final Outbox savedOutbox =
        OutboxTestDataBuilder.builder().action("upserted").build().outbox();
    final OutboxDao resultDao =
        OutboxDaoTestDataBuilder.builder().action("upserted").build().outboxDao();
    Mockito.when(mongodbWritePort.upsertByEventIdentity(inputOutbox)).thenReturn(savedOutbox);

    final OutboxDao actual = repository.upsertByEventIdentity(inputDao);

    Assertions.assertThat(actual).usingRecursiveComparison().isEqualTo(resultDao);
    final InOrder inOrder = Mockito.inOrder(outboxRedisMapper, mongodbWritePort);
    inOrder.verify(outboxRedisMapper).toOutbox(inputDao);
    inOrder.verify(mongodbWritePort).upsertByEventIdentity(inputOutbox);
    inOrder.verify(outboxRedisMapper).toOutboxDao(savedOutbox);
  }

  @Test
  void claimPendingForProcessingShouldMapPresentMongoResultBackToDao() {
    final OutboxDao inputDao = OutboxDaoTestDataBuilder.builder().build().outboxDao();
    final Outbox inputOutbox = OutboxTestDataBuilder.builder().build().outbox();
    final Outbox claimedOutbox =
        OutboxTestDataBuilder.builder().action("claimed").build().outbox();
    final OutboxDao resultDao =
        OutboxDaoTestDataBuilder.builder().action("claimed").build().outboxDao();
    Mockito.when(mongodbWritePort.claimPendingForProcessing(inputOutbox))
        .thenReturn(Optional.of(claimedOutbox));

    final Optional<OutboxDao> actual = repository.claimPendingForProcessing(inputDao);

    Assertions.assertThat(actual)
        .hasValueSatisfying(
            result ->
                Assertions.assertThat(result).usingRecursiveComparison().isEqualTo(resultDao));
    final InOrder inOrder = Mockito.inOrder(outboxRedisMapper, mongodbWritePort);
    inOrder.verify(outboxRedisMapper).toOutbox(inputDao);
    inOrder.verify(mongodbWritePort).claimPendingForProcessing(inputOutbox);
    inOrder.verify(outboxRedisMapper).toOutboxDao(claimedOutbox);
  }

  @Test
  void claimPendingForProcessingShouldReturnEmptyWhenMongoReturnsEmpty() {
    final OutboxDao inputDao = OutboxDaoTestDataBuilder.builder().build().outboxDao();
    final Outbox inputOutbox = OutboxTestDataBuilder.builder().build().outbox();
    Mockito.when(mongodbWritePort.claimPendingForProcessing(inputOutbox)).thenReturn(Optional.empty());

    final Optional<OutboxDao> actual = repository.claimPendingForProcessing(inputDao);

    Assertions.assertThat(actual).isEmpty();
    final InOrder inOrder = Mockito.inOrder(outboxRedisMapper, mongodbWritePort);
    inOrder.verify(outboxRedisMapper).toOutbox(inputDao);
    inOrder.verify(mongodbWritePort).claimPendingForProcessing(inputOutbox);
    Mockito.verify(outboxRedisMapper, Mockito.never()).toOutboxDao(Mockito.any());
  }
}
