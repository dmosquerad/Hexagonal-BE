package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.controller.email.impl;

import com.architecture.hexagonal.contract.inbound.endpoint.rest.email.server.dto.GetBlockedRules200ResponseDto;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.adapter.mail.impl.EmailControllerAdapterImpl;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class EmailControllerImplTest {

  @Mock private EmailControllerAdapterImpl emailControllerAdapterImpl;
  private EmailControllerImpl emailControllerImpl;

  @BeforeEach
  void setUp() {
    emailControllerImpl = new EmailControllerImpl(emailControllerAdapterImpl);
  }

  @Test
  void getBlockedRulesShouldReturnAdapterResponse() {
    final GetBlockedRules200ResponseDto responseDto = new GetBlockedRules200ResponseDto();
    Mockito.when(emailControllerAdapterImpl.getBlockedRules()).thenReturn(responseDto);

    final ResponseEntity<GetBlockedRules200ResponseDto> response =
        emailControllerImpl.getBlockedRules(null);

    Assertions.assertThat(response).isEqualTo(ResponseEntity.ok(responseDto));
    Mockito.verify(emailControllerAdapterImpl).getBlockedRules();
  }
}
