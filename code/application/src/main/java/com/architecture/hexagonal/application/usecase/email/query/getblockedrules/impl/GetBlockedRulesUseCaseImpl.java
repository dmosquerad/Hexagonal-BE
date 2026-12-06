package com.architecture.hexagonal.application.usecase.email.query.getblockedrules.impl;

import com.architecture.hexagonal.application.port.in.query.QueryBus;
import com.architecture.hexagonal.application.service.email.impl.EmailServiceImpl;
import com.architecture.hexagonal.domain.annotation.ApplicationUseCase;
import com.architecture.hexagonal.domain.model.vo.email.EmailBlockRulesVo;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionReadBoundary;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@ApplicationUseCase
public class GetBlockedRulesUseCaseImpl implements QueryBus.WithoutInput<EmailBlockRulesVo> {

  private final TransactionReadBoundary transactionReadBoundary;
  private final EmailServiceImpl emailServiceImpl;

  @Override
  public EmailBlockRulesVo query() {
    return transactionReadBoundary.execute(emailServiceImpl::getBlockedRules);
  }
}
