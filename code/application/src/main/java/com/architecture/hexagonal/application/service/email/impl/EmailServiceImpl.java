package com.architecture.hexagonal.application.service.email.impl;

import com.architecture.hexagonal.domain.annotation.ApplicationService;
import com.architecture.hexagonal.domain.model.vo.email.EmailBlockRulesVo;
import com.architecture.hexagonal.domain.model.vo.email.EmailVo;
import com.architecture.hexagonal.domain.port.out.configuration.EmailConfigurationPort;
import com.architecture.hexagonal.domain.service.EmailBlockPolicy;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@ApplicationService
@RequiredArgsConstructor
public class EmailServiceImpl {
  private final EmailConfigurationPort emailConfigurationPort;

  public EmailBlockRulesVo getBlockedRules() {
    return emailConfigurationPort.getBlockedRules();
  }

  public boolean isEmailBlocked(final @NonNull EmailVo email) {
    return EmailBlockPolicy.isBlocked(email, emailConfigurationPort.getBlockedRules());
  }
}
