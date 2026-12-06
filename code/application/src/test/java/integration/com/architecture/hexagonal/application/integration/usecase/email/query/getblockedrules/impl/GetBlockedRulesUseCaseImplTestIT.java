package com.architecture.hexagonal.application.integration.usecase.email.query.getblockedrules.impl;

import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionReadBoundary;
import com.architecture.hexagonal.application.service.email.impl.EmailServiceImpl;
import com.architecture.hexagonal.application.usecase.email.query.getblockedrules.impl.GetBlockedRulesUseCaseImpl;
import com.architecture.hexagonal.domain.databuilder.model.vo.email.EmailBlockRulesVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.email.EmailBlockRulesVo;
import com.architecture.hexagonal.domain.port.out.configuration.EmailConfigurationPort;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GetBlockedRulesUseCaseImplTestIT {

  @Mock private EmailConfigurationPort emailConfigurationPort;
  @Spy
  private SpyTransactionReadBoundary transactionReadBoundary =
      new SpyTransactionReadBoundary();

  private GetBlockedRulesUseCaseImpl getBlockedRulesUseCaseImpl;

  @BeforeEach
  void setUp() {
    final EmailServiceImpl emailServiceImpl = new EmailServiceImpl(emailConfigurationPort);
    getBlockedRulesUseCaseImpl =
        new GetBlockedRulesUseCaseImpl(transactionReadBoundary, emailServiceImpl);
  }

  @Test
  void getBlockedRulesUseCaseShouldReturnRules() {
    final EmailBlockRulesVo blockedRules =
        EmailBlockRulesVoTestDataBuilder.builder().build().emailBlockRulesVo();

    Mockito.when(emailConfigurationPort.getBlockedRules()).thenReturn(blockedRules);

    final EmailBlockRulesVo result = getBlockedRulesUseCaseImpl.query();

    Assertions.assertThat(result).isSameAs(blockedRules);
    Mockito.verify(transactionReadBoundary).execute(ArgumentMatchers.any());
    Mockito.verify(emailConfigurationPort).getBlockedRules();
  }
}
