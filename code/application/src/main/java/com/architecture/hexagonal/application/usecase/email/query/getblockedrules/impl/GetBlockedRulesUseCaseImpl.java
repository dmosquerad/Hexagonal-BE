package com.architecture.hexagonal.application.usecase.email.query.getblockedrules.impl;

import com.architecture.hexagonal.application.mapper.email.EmailBlockRulesMapper;
import com.architecture.hexagonal.application.model.vo.email.EmailBlockRules;
import com.architecture.hexagonal.application.port.in.query.QueryBus;
import com.architecture.hexagonal.application.service.email.impl.EmailServiceImpl;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionReadBoundary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class GetBlockedRulesUseCaseImpl implements QueryBus.WithoutInput<EmailBlockRules> {

  private final TransactionReadBoundary transactionReadBoundary;
  private final EmailServiceImpl emailServiceImpl;
  private final EmailBlockRulesMapper emailBlockRulesMapper;

  @Override
  public EmailBlockRules query() {
    return transactionReadBoundary.execute(
        () -> emailBlockRulesMapper.toEmailBlockRules(emailServiceImpl.getBlockedRules()));
  }
}
