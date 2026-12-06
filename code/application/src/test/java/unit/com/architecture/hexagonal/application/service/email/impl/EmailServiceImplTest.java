package com.architecture.hexagonal.application.service.email.impl;

import com.architecture.hexagonal.domain.databuilder.model.vo.email.EmailBlockRulesVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.email.EmailBlockRulesVo;
import com.architecture.hexagonal.domain.model.vo.email.factory.EmailVoFactory;
import com.architecture.hexagonal.domain.port.out.configuration.EmailConfigurationPort;
import java.util.Set;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmailServiceImplTest {

  @Mock private EmailConfigurationPort emailConfigurationPort;
  private EmailServiceImpl emailServiceImpl;

  @BeforeEach
  void setUp() {
    emailServiceImpl = new EmailServiceImpl(emailConfigurationPort);
  }

  @Test
  void executeShouldReturnBlockedRulesWhenConfigurationIsAvailable() {
    final EmailBlockRulesVo emailBlockRulesVo =
        EmailBlockRulesVoTestDataBuilder.builder().build().emailBlockRulesVo();

    Mockito.when(emailConfigurationPort.getBlockedRules()).thenReturn(emailBlockRulesVo);

    final EmailBlockRulesVo result = emailServiceImpl.getBlockedRules();

    AssertionsForClassTypes.assertThat(result)
        .usingRecursiveComparison()
        .isEqualTo(emailBlockRulesVo);

    Mockito.verify(emailConfigurationPort).getBlockedRules();
  }

  @Test
  void isEmailBlockedShouldReturnFalseWhenEmailIsAllowed() {
    Mockito.when(emailConfigurationPort.getBlockedRules())
        .thenReturn(EmailBlockRulesVoTestDataBuilder.builder().build().emailBlockRulesVo());

    final boolean result = emailServiceImpl.isEmailBlocked(EmailVoFactory.from("test@example.com"));

    AssertionsForClassTypes.assertThat(result).isFalse();
    Mockito.verify(emailConfigurationPort).getBlockedRules();
  }

  @Test
  void isEmailBlockedShouldReturnTrueWhenEmailIsBlocked() {
    final String email = "test@example.com";
    Mockito.when(emailConfigurationPort.getBlockedRules())
        .thenReturn(
            EmailBlockRulesVoTestDataBuilder.builder()
                .email(Set.of(email))
                .build()
                .emailBlockRulesVo());

    final boolean result = emailServiceImpl.isEmailBlocked(EmailVoFactory.from(email));

    AssertionsForClassTypes.assertThat(result).isTrue();
    Mockito.verify(emailConfigurationPort).getBlockedRules();
  }
}
