package com.architecture.hexagonal.application.integration.usecase.email.query.getblockedrules.impl;

import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionReadBoundary;
import com.architecture.hexagonal.application.service.email.impl.EmailServiceImpl;
import com.architecture.hexagonal.application.usecase.email.query.getblockedrules.impl.GetBlockedRulesUseCaseImpl;
import com.architecture.hexagonal.domain.databuilder.model.vo.email.EmailBlockRulesVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.email.EmailBlockRulesVo;
import com.architecture.hexagonal.domain.port.out.configuration.EmailConfigurationPort;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig(
    {
      GetBlockedRulesUseCaseImpl.class,
      EmailServiceImpl.class,
      SpyTransactionReadBoundary.class
    })
class GetBlockedRulesUseCaseImplTestIT {

  @MockitoBean private EmailConfigurationPort emailConfigurationPort;
  @MockitoSpyBean private SpyTransactionReadBoundary transactionReadBoundary;
  @Autowired private GetBlockedRulesUseCaseImpl getBlockedRulesUseCaseImpl;

  @Test
  void getBlockedRulesUseCaseShouldReturnRules() {
    final EmailBlockRulesVo blockedRulesVo =
        EmailBlockRulesVoTestDataBuilder.builder().build().emailBlockRulesVo();
    Mockito.when(emailConfigurationPort.getBlockedRules()).thenReturn(blockedRulesVo);

    final EmailBlockRulesVo result = getBlockedRulesUseCaseImpl.query();

    Assertions.assertThat(result).isSameAs(blockedRulesVo);
    Mockito.verify(transactionReadBoundary).execute(ArgumentMatchers.any());
    Mockito.verify(emailConfigurationPort).getBlockedRules();
  }
}
