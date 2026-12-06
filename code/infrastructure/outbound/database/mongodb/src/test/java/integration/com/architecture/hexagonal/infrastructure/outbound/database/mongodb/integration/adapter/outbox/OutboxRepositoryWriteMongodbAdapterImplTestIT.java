package com.architecture.hexagonal.infrastructure.outbound.database.mongodb.integration.adapter.outbox;

import com.architecture.hexagonal.domain.databuilder.model.entity.outbox.OutboxTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.entity.user.UserTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.payload.PayloadVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.outbox.Outbox;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.model.vo.payload.ActionType;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.infrastructure.outbound.database.mongodb.adapter.outbox.OutboxRepositoryWriteMongodbAdapterImpl;
import com.architecture.hexagonal.infrastructure.outbound.database.mongodb.config.MongodbIT;
import com.architecture.hexagonal.infrastructure.outbound.database.mongodb.config.MongodbTestApplication;
import com.architecture.hexagonal.infrastructure.outbound.database.mongodb.data.outbox.OutboxDao;
import com.architecture.hexagonal.infrastructure.outbound.database.mongodb.databuilder.data.outbox.OutboxDaoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.mongodb.mapper.outbox.OutboxDaoMapper;
import com.architecture.hexagonal.infrastructure.outbound.database.mongodb.mapper.outbox.OutboxDoFromMongodbMapper;
import com.architecture.hexagonal.infrastructure.outbound.database.mongodb.repository.outbox.OutboxWriteMongodbRepository;
import java.util.Optional;
import java.util.UUID;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

@SpringBootTest(classes = {OutboxRepositoryWriteMongodbAdapterImpl.class})
@ContextConfiguration(classes = MongodbTestApplication.class)
class OutboxRepositoryWriteMongodbAdapterImplTestIT extends MongodbIT {

  @Autowired private OutboxRepositoryWriteMongodbAdapterImpl outboxRepositoryWriteMongodbAdapterImpl;

  @MockitoSpyBean private OutboxDoFromMongodbMapper outboxDoFromMongodbMapper;

  @MockitoSpyBean private OutboxDaoMapper outboxDaoMapper;

  @MockitoBean private OutboxWriteMongodbRepository outboxWriteMongodbRepository;

  @Test
  void saveShouldPersistOutboxEventAndReturnOutboxDo() {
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

    final OutboxDao outboxDao = outboxDaoMapper.toOutboxDao(outbox);
    Mockito.clearInvocations(outboxDaoMapper);
    Mockito.when(outboxWriteMongodbRepository.upsertByEventIdentity(Mockito.any(OutboxDao.class)))
        .thenReturn(outboxDao);

    final Outbox result = outboxRepositoryWriteMongodbAdapterImpl.upsertByEventIdentity(outbox);

    AssertionsForClassTypes.assertThat(result)
        .usingRecursiveComparison()
        .ignoringFieldsOfTypes(UUID.class)
        .isEqualTo(outbox);

    Mockito.verify(outboxDaoMapper).toOutboxDao(outbox);
    final ArgumentCaptor<OutboxDao> outboxDaoCaptor = ArgumentCaptor.forClass(OutboxDao.class);
    Mockito.verify(outboxWriteMongodbRepository).upsertByEventIdentity(outboxDaoCaptor.capture());
    Mockito.verify(outboxDoFromMongodbMapper).toOutbox(outboxDaoCaptor.getValue());
  }

  @Test
  void claimPendingForProcessingShouldReturnMappedOutboxWhenClaimSucceeds() {
    final Outbox outbox =
        OutboxTestDataBuilder.<User>builder().processedAt(null).build().outbox();
    final OutboxDao claimedOutbox =
        OutboxDaoTestDataBuilder.builder()
            .status(StatusVo.PROCESSING)
            .retryCount(1)
            .build()
            .outboxDao();
    Mockito.when(
            outboxWriteMongodbRepository.claimPendingForProcessing(
                Mockito.any(OutboxDao.class)))
        .thenReturn(claimedOutbox);

    final Optional<Outbox> result = outboxRepositoryWriteMongodbAdapterImpl.claimPendingForProcessing(outbox);

    AssertionsForClassTypes.assertThat(result).isPresent();
    Mockito.verify(outboxDaoMapper).toOutboxDao(outbox);
    Mockito.verify(outboxWriteMongodbRepository)
        .claimPendingForProcessing(Mockito.any(OutboxDao.class));
    Mockito.verify(outboxDoFromMongodbMapper).toOutbox(claimedOutbox);
  }

  @Test
  void claimPendingForProcessingShouldReturnEmptyWhenNoOutboxCanBeClaimed() {
    final Outbox outbox =
        OutboxTestDataBuilder.<User>builder().processedAt(null).build().outbox();
    Mockito.when(
            outboxWriteMongodbRepository.claimPendingForProcessing(
                Mockito.any(OutboxDao.class)))
        .thenReturn(null);

    final Optional<Outbox> result = outboxRepositoryWriteMongodbAdapterImpl.claimPendingForProcessing(outbox);

    AssertionsForClassTypes.assertThat(result).isEmpty();
    Mockito.verify(outboxDaoMapper).toOutboxDao(outbox);
    Mockito.verify(outboxWriteMongodbRepository)
        .claimPendingForProcessing(Mockito.any(OutboxDao.class));
    Mockito.verifyNoInteractions(outboxDoFromMongodbMapper);
  }
}
