package com.architecture.hexagonal.application.usecase.email.query.getblockedrules.impl;

import com.architecture.hexagonal.application.service.email.EmailService;
import com.architecture.hexagonal.application.usecase.email.query.getblockedrules.GetBlockedRulesUseCase;
import com.architecture.hexagonal.domain.annotation.ApplicationUseCase;
import com.architecture.hexagonal.domain.model.vo.email.EmailBlockRulesVo;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionReadBoundary;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@ApplicationUseCase
public class GetBlockedRulesUseCaseImpl implements GetBlockedRulesUseCase {

  private final TransactionReadBoundary transactionReadBoundary;
  private final EmailService emailService;

  @Override
  public EmailBlockRulesVo query() {
    return transactionReadBoundary.execute(emailService::getBlockedRules);
  }
}
