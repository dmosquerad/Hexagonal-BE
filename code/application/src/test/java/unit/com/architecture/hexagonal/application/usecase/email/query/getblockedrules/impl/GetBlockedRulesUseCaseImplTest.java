package com.architecture.hexagonal.application.usecase.email.query.getblockedrules.impl;

import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionReadBoundary;
import com.architecture.hexagonal.application.service.email.impl.EmailServiceImpl;
import com.architecture.hexagonal.domain.databuilder.model.vo.email.EmailBlockRulesVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.email.EmailBlockRulesVo;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionReadBoundary;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GetBlockedRulesUseCaseImplTest {

  @Mock private EmailServiceImpl emailServiceImpl;

  @Spy private TransactionReadBoundary transactionBoundary = new SpyTransactionReadBoundary();

  private GetBlockedRulesUseCaseImpl getBlockedRulesUseCaseImpl;

  @BeforeEach
  void setUp() {
    getBlockedRulesUseCaseImpl =
        new GetBlockedRulesUseCaseImpl(transactionBoundary, emailServiceImpl);
  }

  @Test
  void getShouldReturnBlockedRules() {
    final EmailBlockRulesVo blockedRulesVo =
        EmailBlockRulesVoTestDataBuilder.builder().build().emailBlockRulesVo();
    Mockito.when(emailServiceImpl.getBlockedRules()).thenReturn(blockedRulesVo);

    final EmailBlockRulesVo result = getBlockedRulesUseCaseImpl.query();

    AssertionsForClassTypes.assertThat(result).isSameAs(blockedRulesVo);
    Mockito.verify(emailServiceImpl).getBlockedRules();
    Mockito.verify(transactionBoundary).execute(Mockito.any());
  }
}
