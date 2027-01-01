package com.architecture.hexagonal.infrastructure.bus.handler.aspect;

import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.application.service.email.impl.EmailServiceImpl;
import com.architecture.hexagonal.application.service.user.impl.UserServiceImpl;
import com.architecture.hexagonal.application.usecase.email.query.getblockedrules.impl.GetBlockedRulesUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.create.impl.CreateUserUseCaseImpl;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.databuilder.model.vo.email.EmailBlockRulesVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.email.EmailBlockRulesVo;
import com.architecture.hexagonal.domain.model.vo.email.factory.EmailVoFactory;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionReadBoundary;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionWriteBoundary;
import com.architecture.hexagonal.infrastructure.bus.handler.decorator.HandlerExecutionDecorator;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.util.Set;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(classes = HandlerExecutionAspectTestIT.class)
@SpringBootConfiguration
@EnableAutoConfiguration
@Import({
  HandlerExecutionAspect.class,
  HandlerExecutionDecorator.class,
  CreateUserUseCaseImpl.class,
  GetBlockedRulesUseCaseImpl.class
})
class HandlerExecutionAspectTestIT {

  @MockitoBean private Validator validator;
  @MockitoBean private TransactionWriteBoundary transactionWriteBoundary;
  @MockitoBean private TransactionReadBoundary transactionReadBoundary;
  @MockitoBean private EmailServiceImpl emailServiceImpl;
  @MockitoBean private UserServiceImpl userServiceImpl;
  @Autowired private CreateUserUseCaseImpl createUserUseCaseImpl;
  @Autowired private GetBlockedRulesUseCaseImpl getBlockedRulesUseCaseImpl;

  @Test
  void autoConfigurationInterceptsApplicationUseCases() {
    final CreateUserCommand command =
        CreateUserCommand.builder()
            .email(EmailVoFactory.from("test@example.com"))
            .name("Test")
            .build();
    final User user = Mockito.mock(User.class);
    final EmailBlockRulesVo emailBlockRules =
        EmailBlockRulesVoTestDataBuilder.builder().build().emailBlockRulesVo();
    Mockito.when(validator.validate(command)).thenReturn(Set.of());
    Mockito.when(transactionWriteBoundary.execute(Mockito.any())).thenReturn(user);
    Mockito.when(transactionReadBoundary.execute(Mockito.any())).thenReturn(emailBlockRules);

    Assertions.assertThat(createUserUseCaseImpl.execute(command)).isSameAs(user);
    Assertions.assertThat(getBlockedRulesUseCaseImpl.query()).isSameAs(emailBlockRules);
    Mockito.verify(validator).validate(command);
    Mockito.verifyNoMoreInteractions(validator);
  }

  @Test
  void validationViolationsAreRejectedByTheSpringProxy() {
    final CreateUserCommand command =
        CreateUserCommand.builder()
            .email(EmailVoFactory.from("test@example.com"))
            .name("Test")
            .build();
    @SuppressWarnings("unchecked")
    final ConstraintViolation<CreateUserCommand> violation = Mockito.mock(ConstraintViolation.class);
    Mockito.when(validator.validate(command)).thenReturn(Set.of(violation));

    Assertions.assertThatThrownBy(() -> createUserUseCaseImpl.execute(command))
        .isInstanceOf(ConstraintViolationException.class);
    Mockito.verifyNoInteractions(transactionWriteBoundary, emailServiceImpl, userServiceImpl);
  }
}
