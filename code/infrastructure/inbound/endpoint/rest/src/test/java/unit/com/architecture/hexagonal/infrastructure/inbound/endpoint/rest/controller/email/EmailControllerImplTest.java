package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.controller.email;

import com.architecture.hexagonal.contract.inbound.endpoint.rest.email.server.dto.EmailBlockRulesResponseDto;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.adapter.mail.EmailControllerAdapter;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class EmailControllerImplTest {

  @InjectMocks private EmailControllerImpl emailControllerImpl;

  @Mock private EmailControllerAdapter emailControllerAdapter;

  @Test
  void getBlockedRulesShouldReturnAdapterResponse() {
    final EmailBlockRulesResponseDto responseDto = new EmailBlockRulesResponseDto();
    Mockito.when(emailControllerAdapter.getBlockedRules()).thenReturn(responseDto);

    final ResponseEntity<EmailBlockRulesResponseDto> response =
        emailControllerImpl.getBlockedRules();

    Assertions.assertThat(response).isEqualTo(ResponseEntity.ok(responseDto));
    Mockito.verify(emailControllerAdapter).getBlockedRules();
  }
}
