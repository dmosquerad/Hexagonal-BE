package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.adapter.mail.impl;

import com.architecture.hexagonal.application.usecase.email.query.getblockedrules.impl.GetBlockedRulesUseCaseImpl;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.email.server.dto.EmailBlockRulesResponseDto;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.config.RestClockConfig.RestBeanNaming;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.email.EmailBlockRulesResponseDtoMapper;
import java.time.Clock;
import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmailControllerAdapterImpl {

  private final GetBlockedRulesUseCaseImpl getBlockedRulesUseCaseImpl;
  private final EmailBlockRulesResponseDtoMapper emailBlockRulesResponseDtoMapper;

  @Qualifier(RestBeanNaming.REST_CLOCK)
  private final Clock clock;

  public EmailBlockRulesResponseDto getBlockedRules() {
    return emailBlockRulesResponseDtoMapper.toEmailBlockRulesResponseDto(
        getBlockedRulesUseCaseImpl.query(), OffsetDateTime.now(clock));
  }
}
