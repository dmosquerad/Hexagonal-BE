package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.adapter.mail;

import com.architecture.hexagonal.contract.inbound.endpoint.rest.email.server.dto.EmailBlockRulesResponseDto;

public interface EmailControllerAdapter {

  EmailBlockRulesResponseDto getBlockedRules();
}
