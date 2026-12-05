package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.adapter.mail;

import com.architecture.hexagonal.application.usecase.email.query.getblockedrules.GetBlockedRulesUseCase;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.email.server.dto.EmailBlockRulesResponseDto;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.config.RestClockConfig;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.email.EmailBlockRulesResponseDtoMapper;
import java.time.Clock;
import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmailControllerAdapterImpl implements EmailControllerAdapter {

  private final GetBlockedRulesUseCase getBlockedRulesUseCase;
  private final EmailBlockRulesResponseDtoMapper emailBlockRulesResponseDtoMapper;

  @Qualifier(RestClockConfig.REST_CLOCK)
  private final Clock clock;

  @Override
  public EmailBlockRulesResponseDto getBlockedRules() {
    return emailBlockRulesResponseDtoMapper.toEmailBlockRulesResponseDto(
        getBlockedRulesUseCase.query(), OffsetDateTime.now(clock));
  }
}
