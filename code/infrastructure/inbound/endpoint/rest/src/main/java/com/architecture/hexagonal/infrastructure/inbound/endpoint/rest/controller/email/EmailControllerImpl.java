package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.controller.email;

import com.architecture.hexagonal.contract.inbound.endpoint.rest.email.server.controller.EmailsApi;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.email.server.dto.EmailBlockRulesResponseDto;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.adapter.mail.EmailControllerAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class EmailControllerImpl implements EmailsApi {

  private final EmailControllerAdapter emailControllerAdapter;

  @Override
  public ResponseEntity<EmailBlockRulesResponseDto> getBlockedRules() {
    return ResponseEntity.ok(emailControllerAdapter.getBlockedRules());
  }
}
