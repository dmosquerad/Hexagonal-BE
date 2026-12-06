package com.architecture.hexagonal.infrastructure.outbound.database.mongodb.adapter.outbox;

import com.architecture.hexagonal.domain.databuilder.model.entity.outbox.OutboxTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.entity.user.UserTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.payload.PayloadVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.outbox.Outbox;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.model.vo.payload.ActionType;
import com.architecture.hexagonal.infrastructure.outbound.database.mongodb.data.outbox.OutboxDao;
import com.architecture.hexagonal.infrastructure.outbound.database.mongodb.databuilder.data.outbox.OutboxDaoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.mongodb.mapper.outbox.OutboxDaoMapper;
import com.architecture.hexagonal.infrastructure.outbound.database.mongodb.mapper.outbox.OutboxDoFromMongodbMapper;
import com.architecture.hexagonal.infrastructure.outbound.database.mongodb.repository.outbox.OutboxWriteMongodbRepository;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OutboxWriteMongodbAdapterImplTest {

  @Mock private OutboxWriteMongodbRepository outboxWriteMongodbRepository;

  @Spy
  private OutboxDoFromMongodbMapper outboxDoFromMongodbMapper =
      Mappers.getMapper(OutboxDoFromMongodbMapper.class);

  @Spy private OutboxDaoMapper outboxDaoMapper = Mappers.getMapper(OutboxDaoMapper.class);
  private OutboxRepositoryWriteMongodbAdapterImpl outboxRepositoryWriteMongodbAdapterImpl;

  @BeforeEach
  void setUp() {
    outboxRepositoryWriteMongodbAdapterImpl =
        new OutboxRepositoryWriteMongodbAdapterImpl(
            outboxWriteMongodbRepository, outboxDoFromMongodbMapper, outboxDaoMapper);
  }

  @Test
  void saveShouldPersistOutboxEventWhenEventIsValid() {
    final Outbox outbox =
        OutboxTestDataBuilder.<User>builder()
            .action(ActionType.UserActionType.USER_CREATED.getActionType())
            .payload(
                PayloadVoTestDataBuilder.<User>builder()
                    .data(UserTestDataBuilder.builder().build().user())
                    .build()
                    .payloadVo())
            .build()
            .outbox();
    final OutboxDao outboxDao = OutboxDaoTestDataBuilder.builder().build().outboxDao();

    Mockito.when(outboxWriteMongodbRepository.upsertByEventIdentity(Mockito.any(OutboxDao.class)))
        .thenReturn(outboxDao);

    final Outbox result = outboxRepositoryWriteMongodbAdapterImpl.upsertByEventIdentity(outbox);

    AssertionsForClassTypes.assertThat(result).usingRecursiveComparison().isEqualTo(outbox);

    Mockito.verify(outboxDaoMapper).toOutboxDao(outbox);
    Mockito.verify(outboxWriteMongodbRepository)
        .upsertByEventIdentity(Mockito.any(OutboxDao.class));
    Mockito.verify(outboxDoFromMongodbMapper).toOutbox(outboxDao);
  }
}
