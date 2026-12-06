package com.architecture.hexagonal.application.usecase.inbox.command.retry.impl;

import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionReadBoundary;
import com.architecture.hexagonal.application.service.inbox.impl.InboxServiceImpl;
import com.architecture.hexagonal.domain.databuilder.model.entity.inbox.InboxTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.inbox.Inbox;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionReadBoundary;
import java.util.List;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RetryInboxUseCaseImplTest {

  @Mock private InboxServiceImpl inboxServiceImpl;

  @Spy private TransactionReadBoundary transactionReadBoundary = new SpyTransactionReadBoundary();

  private RetryInboxUseCaseImpl retryInboxUseCaseImpl;

  @BeforeEach
  void setUp() {
    retryInboxUseCaseImpl = new RetryInboxUseCaseImpl(transactionReadBoundary, inboxServiceImpl);
  }

  @Test
  void getShouldProcessPendingEventsForUserAggregateType() {
    final Inbox inbox = InboxTestDataBuilder.builder().build().inbox();
    Mockito.when(inboxServiceImpl.findPending(Mockito.any(AggregateTypeVo.class)))
        .thenReturn(List.of(inbox));

    final Void result = retryInboxUseCaseImpl.execute();

    AssertionsForClassTypes.assertThat(result).isNull();

    Mockito.verify(inboxServiceImpl).findPending(AggregateTypeVo.USER);
    Mockito.verify(transactionReadBoundary).execute(Mockito.any());
    Mockito.verify(inboxServiceImpl).process(inbox);
  }
}
