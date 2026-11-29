package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.controller;

import com.architecture.hexagonal.application.usecase.email.query.getblockedrules.GetBlockedRulesUseCase;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.email.server.controller.EmailsApi;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.email.server.dto.EmailBlockRulesResponseDto;
import com.architecture.hexagonal.domain.model.vo.email.EmailBlockRulesVo;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.config.RestClockConfig;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.email.EmailBlockRulesDtoMapper;
import java.time.Clock;
import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class EmailControllerImpl implements EmailsApi {

  private final GetBlockedRulesUseCase getBlockedRulesUseCase;
  private final EmailBlockRulesDtoMapper emailBlockRulesDtoMapper;

  @Qualifier(RestClockConfig.REST_CLOCK)
  private final Clock clock;

  @Override
  public ResponseEntity<EmailBlockRulesResponseDto> getBlockedRules() {
    return ResponseEntity.ok(buildEmailBlockRulesResponse(getBlockedRulesUseCase.handle()));
  }

  private EmailBlockRulesResponseDto buildEmailBlockRulesResponse(
      final EmailBlockRulesVo emailBlockRulesVo) {
    final EmailBlockRulesResponseDto emailBlockRulesResponseDto = new EmailBlockRulesResponseDto();
    emailBlockRulesResponseDto.setDate(OffsetDateTime.now(clock));
    emailBlockRulesResponseDto.setStatus(HttpStatus.OK.value());
    emailBlockRulesResponseDto.setData(
        emailBlockRulesDtoMapper.toEmailBlockRulesDto(emailBlockRulesVo));
    return emailBlockRulesResponseDto;
  }
}
