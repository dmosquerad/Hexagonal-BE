package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.adapter.mail.impl;

import com.architecture.hexagonal.application.usecase.email.query.getblockedrules.impl.GetBlockedRulesUseCaseImpl;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.email.server.dto.GetBlockedRules200ResponseDto;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.config.RestClockConfig.RestBeanNaming;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.email.GetBlockedRulesResponseDtoMapper;
import java.time.Clock;
import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmailControllerAdapterImpl {

  private final GetBlockedRulesUseCaseImpl getBlockedRulesUseCaseImpl;
  private final GetBlockedRulesResponseDtoMapper getBlockedRulesResponseDtoMapper;

  @Qualifier(RestBeanNaming.REST_CLOCK)
  private final Clock clock;

  public GetBlockedRules200ResponseDto getBlockedRules() {
    return getBlockedRulesResponseDtoMapper.toGetBlockedRules200ResponseDto(
        getBlockedRulesUseCaseImpl.query(), OffsetDateTime.now(clock));
  }
}
