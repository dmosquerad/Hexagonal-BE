package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.adapter.mail.impl;

import com.architecture.hexagonal.application.usecase.email.query.getblockedrules.impl.GetBlockedRulesUseCaseImpl;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.email.server.dto.GetBlockedRules200ResponseDto;
import com.architecture.hexagonal.domain.databuilder.model.vo.email.EmailBlockRulesVoTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.time.TestTime;
import com.architecture.hexagonal.domain.exception.DomainException;
import com.architecture.hexagonal.domain.model.vo.email.EmailBlockRulesVo;
import com.architecture.hexagonal.domain.model.vo.exception.FailureType;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto.GetBlockedRules200ResponseDtoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.email.GetBlockedRulesResponseDtoMapper;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Set;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmailControllerAdapterImplTest {

  @Mock private GetBlockedRulesUseCaseImpl getBlockedRulesUseCaseImpl;

  @Mock private GetBlockedRulesResponseDtoMapper getBlockedRulesResponseDtoMapper;

  @Spy private Clock clock = TestTime.FIXED_CLOCK;
  private EmailControllerAdapterImpl emailControllerAdapterImpl;

  @BeforeEach
  void setUp() {
    emailControllerAdapterImpl =
        new EmailControllerAdapterImpl(
            getBlockedRulesUseCaseImpl, getBlockedRulesResponseDtoMapper, clock);
  }

  @Test
  void getBlockedRulesShouldReturnOkBlockRulesResponseWhenBlockedRulesExist() {
    final EmailBlockRulesVo emailBlockRulesVo =
        EmailBlockRulesVoTestDataBuilder.builder()
            .email(Set.of("test@example.com"))
            .host(Set.of("example"))
            .tld(Set.of("com"))
            .domain(Set.of("example.com"))
            .username(Set.of("test"))
            .build()
            .emailBlockRulesVo();

    final GetBlockedRules200ResponseDto expectedResponse =
        GetBlockedRules200ResponseDtoTestDataBuilder.builder()
            .build()
            .getBlockedRules200ResponseDto();

    Mockito.when(getBlockedRulesUseCaseImpl.query()).thenReturn(emailBlockRulesVo);
    Mockito.when(
            getBlockedRulesResponseDtoMapper.toGetBlockedRules200ResponseDto(
                emailBlockRulesVo, OffsetDateTime.now(TestTime.FIXED_CLOCK)))
        .thenReturn(expectedResponse);

    final GetBlockedRules200ResponseDto actualResponse =
        emailControllerAdapterImpl.getBlockedRules();

    AssertionsForClassTypes.assertThat(actualResponse)
        .usingRecursiveComparison()
        .isEqualTo(expectedResponse);

    Mockito.verify(getBlockedRulesUseCaseImpl).query();
    Mockito.verify(getBlockedRulesResponseDtoMapper)
        .toGetBlockedRules200ResponseDto(
            emailBlockRulesVo, OffsetDateTime.now(TestTime.FIXED_CLOCK));
    Mockito.verify(clock).instant();
  }

  @Test
  void getBlockedRulesShouldPropagateDomainExceptionWhenDomainExceptionOccurs() {
    final String errorMessage = "domain exception";

    Mockito.when(getBlockedRulesUseCaseImpl.query())
        .thenThrow(new DomainException(errorMessage, FailureType.NON_RETRYABLE));

    AssertionsForClassTypes.assertThatThrownBy(() -> emailControllerAdapterImpl.getBlockedRules())
        .isInstanceOf(DomainException.class)
        .hasMessage(errorMessage);

    Mockito.verify(getBlockedRulesUseCaseImpl).query();
  }

  @Test
  void getBlockedRulesShouldPropagateRuntimeExceptionWhenUnexpectedExceptionOccurs() {
    final String errorMessage = "Unexpected error";

    Mockito.when(getBlockedRulesUseCaseImpl.query()).thenThrow(new RuntimeException(errorMessage));

    AssertionsForClassTypes.assertThatThrownBy(() -> emailControllerAdapterImpl.getBlockedRules())
        .isInstanceOf(RuntimeException.class)
        .hasMessage(errorMessage);

    Mockito.verify(getBlockedRulesUseCaseImpl).query();
  }
}
