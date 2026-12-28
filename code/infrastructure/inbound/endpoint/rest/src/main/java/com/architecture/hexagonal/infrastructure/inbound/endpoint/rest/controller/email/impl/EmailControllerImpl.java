package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.controller.email.impl;

import com.architecture.hexagonal.contract.inbound.endpoint.rest.email.server.controller.EmailsApi;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.email.server.dto.GetBlockedRules200ResponseDto;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.adapter.mail.impl.EmailControllerAdapterImpl;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class EmailControllerImpl implements EmailsApi {

  private final EmailControllerAdapterImpl emailControllerAdapterImpl;

  @Override
  @Bulkhead(name = "get-blocked-rules", configuration = "rest", type = Bulkhead.Type.SEMAPHORE)
  @RateLimiter(name = "get-blocked-rules", configuration = "rest", permits = 1)
  public ResponseEntity<GetBlockedRules200ResponseDto> getBlockedRules(final String traceId) {
    return ResponseEntity.ok(emailControllerAdapterImpl.getBlockedRules());
  }
}
