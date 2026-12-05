package com.architecture.hexagonal.boot.integration.config;

import com.architecture.hexagonal.boot.config.ApplicationServiceComponentScanConfiguration;
import com.architecture.hexagonal.boot.config.ApplicationUseCaseComponentScanConfiguration;
import com.architecture.hexagonal.domain.port.out.configuration.EmailConfigurationPort;
import com.architecture.hexagonal.domain.port.out.inbox.InboxProcess;
import com.architecture.hexagonal.domain.port.out.repository.inbox.InboxRepositoryReadPort;
import com.architecture.hexagonal.domain.port.out.repository.inbox.InboxRepositoryWritePort;
import com.architecture.hexagonal.domain.port.out.configuration.SchedulerConfigurationPort;
import com.architecture.hexagonal.domain.port.out.repository.outbox.OutboxRepositoryReadPort;
import com.architecture.hexagonal.domain.port.out.repository.outbox.OutboxRepositoryWritePort;
import com.architecture.hexagonal.domain.port.out.repository.user.UserRepositoryReadPort;
import com.architecture.hexagonal.domain.port.out.repository.user.UserRepositoryWritePort;
import com.architecture.hexagonal.domain.model.event.user.UserCreatedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserDeletedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserUpdatedEvent;
import com.architecture.hexagonal.domain.port.out.event.EventPublisher;
import com.architecture.hexagonal.domain.port.out.outbox.OutboxProcess;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionReadBoundary;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionWriteBoundary;
import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.application.service.email.impl.EmailServiceImpl;
import com.architecture.hexagonal.application.service.user.impl.UserServiceImpl;
import com.architecture.hexagonal.application.service.inbox.impl.InboxServiceImpl;
import com.architecture.hexagonal.application.service.outbox.impl.OutboxServiceImpl;
import com.architecture.hexagonal.application.usecase.email.query.getblockedrules.GetBlockedRulesUseCase;
import com.architecture.hexagonal.application.usecase.inbox.command.persist.PersistInboxUseCase;
import com.architecture.hexagonal.application.usecase.inbox.command.retry.RetryInboxUseCase;
import com.architecture.hexagonal.application.usecase.outbox.command.retry.RetryOutboxUseCase;
import com.architecture.hexagonal.application.usecase.user.command.create.CreateUserUseCase;
import com.architecture.hexagonal.application.usecase.user.command.delete.DeleteUserUseCase;
import com.architecture.hexagonal.application.usecase.user.command.patch.PatchUserUseCase;
import com.architecture.hexagonal.application.usecase.user.command.update.UpdateUserUseCase;
import com.architecture.hexagonal.application.usecase.user.query.exists.UserExistsUseCase;
import com.architecture.hexagonal.application.usecase.user.query.findbyid.FindUserByUserIdUseCase;
import com.architecture.hexagonal.application.usecase.user.query.getall.GetAllUsersUseCase;
import com.architecture.hexagonal.infrastructure.bus.handler.aspect.HandlerExecutionAspect;
import com.architecture.hexagonal.infrastructure.bus.handler.decorator.HandlerExecutionDecorator;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.util.Set;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.aop.support.AopUtils;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(
    classes = {
      ApplicationServiceComponentScanConfiguration.class,
      ApplicationUseCaseComponentScanConfiguration.class
    })
@EnableAspectJAutoProxy
@Import({HandlerExecutionDecorator.class, HandlerExecutionAspect.class})
class ApplicationServiceComponentScanConfigurationTestIT {

  @MockitoBean private Validator validator;

  @Autowired private EmailServiceImpl emailService;

  @Autowired private UserServiceImpl userService;

  @Autowired private OutboxServiceImpl outboxService;

  @Autowired private InboxServiceImpl inboxService;

  @Autowired private GetBlockedRulesUseCase getBlockedRulesUseCase;

  @Autowired private CreateUserUseCase createUserUseCase;

  @Autowired private DeleteUserUseCase deleteUserUseCase;

  @Autowired private UserExistsUseCase userExistsUseCase;

  @Autowired private FindUserByUserIdUseCase findUserByUserIdUseCase;

  @Autowired private GetAllUsersUseCase getAllUsersUseCase;

  @Autowired private PatchUserUseCase patchUserUseCase;

  @Autowired private UpdateUserUseCase updateUserUseCase;

  @Autowired private RetryOutboxUseCase retryOutboxUseCase;

  @Autowired private PersistInboxUseCase persistInboxUseCase;

  @Autowired private RetryInboxUseCase retryInboxUseCase;

  @MockitoBean private EmailConfigurationPort emailConfigurationPort;

  @MockitoBean private UserRepositoryReadPort userRepositoryReadPort;

  @MockitoBean private UserRepositoryWritePort userRepositoryWritePort;

  @MockitoBean private EventPublisher<UserCreatedEvent> userCreatedEventPublisher;

  @MockitoBean private EventPublisher<UserDeletedEvent> userDeletedEventPublisher;

  @MockitoBean private EventPublisher<UserUpdatedEvent> userUpdatedEventPublisher;

  @MockitoBean private OutboxRepositoryReadPort outboxRepositoryReadPort;

  @MockitoBean private OutboxRepositoryWritePort outboxRepositoryWritePort;

  @MockitoBean private OutboxProcess outboxProcess;

  @MockitoBean private InboxRepositoryReadPort inboxRepositoryReadPort;

  @MockitoBean private InboxRepositoryWritePort inboxRepositoryWritePort;

  @MockitoBean private InboxProcess inboxProcess;

  @MockitoBean private SchedulerConfigurationPort schedulerConfigurationPort;

  @MockitoBean private TransactionReadBoundary transactionReadBoundary;

  @MockitoBean private TransactionWriteBoundary transactionWriteBoundary;

  @Test
  void shouldRegisterApplicationServicesAndUseCases() {
    Assertions.assertThat(emailService).isNotNull();
    Assertions.assertThat(userService).isNotNull();
    Assertions.assertThat(outboxService).isNotNull();
    Assertions.assertThat(inboxService).isNotNull();
    Assertions.assertThat(getBlockedRulesUseCase).isNotNull();
    Assertions.assertThat(createUserUseCase).isNotNull();
    Assertions.assertThat(deleteUserUseCase).isNotNull();
    Assertions.assertThat(userExistsUseCase).isNotNull();
    Assertions.assertThat(findUserByUserIdUseCase).isNotNull();
    Assertions.assertThat(getAllUsersUseCase).isNotNull();
    Assertions.assertThat(patchUserUseCase).isNotNull();
    Assertions.assertThat(updateUserUseCase).isNotNull();
    Assertions.assertThat(retryOutboxUseCase).isNotNull();
    Assertions.assertThat(persistInboxUseCase).isNotNull();
    Assertions.assertThat(retryInboxUseCase).isNotNull();
    Assertions.assertThat(AopUtils.isAopProxy(retryInboxUseCase)).isTrue();
  }
}
