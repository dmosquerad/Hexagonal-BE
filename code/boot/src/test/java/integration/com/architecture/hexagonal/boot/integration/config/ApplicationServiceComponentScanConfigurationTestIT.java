package com.architecture.hexagonal.boot.integration.config;

import com.architecture.hexagonal.boot.application.config.ApplicationServiceComponentScanConfiguration;
import com.architecture.hexagonal.boot.application.config.ApplicationUseCaseComponentScanConfiguration;
import com.architecture.hexagonal.domain.port.out.configuration.EmailConfigurationPort;
import com.architecture.hexagonal.domain.port.out.inbox.InboxProcess;
import com.architecture.hexagonal.domain.port.out.repository.inbox.InboxRepositoryReadPort;
import com.architecture.hexagonal.domain.port.out.repository.inbox.InboxRepositoryWritePort;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencyAsynchronousRepositoryPort;
import com.architecture.hexagonal.domain.port.out.repository.idempotency.IdempotencySynchronousRepositoryPort;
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
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencyAsynchronousServiceImpl;
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencySynchronousServiceImpl;
import com.architecture.hexagonal.application.service.user.impl.UserServiceImpl;
import com.architecture.hexagonal.application.service.inbox.impl.InboxServiceImpl;
import com.architecture.hexagonal.application.service.outbox.impl.OutboxServiceImpl;
import com.architecture.hexagonal.application.usecase.email.query.getblockedrules.impl.GetBlockedRulesUseCaseImpl;
import com.architecture.hexagonal.application.usecase.inbox.command.persist.impl.PersistInboxUseCaseImpl;
import com.architecture.hexagonal.application.usecase.inbox.command.retry.impl.RetryInboxUseCaseImpl;
import com.architecture.hexagonal.application.usecase.outbox.command.retry.impl.RetryOutboxUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.create.impl.CreateUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.delete.impl.DeleteUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.patch.impl.PatchUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.update.impl.UpdateUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.query.exists.impl.UserExistsUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.query.findbyid.impl.FindUserByUserIdUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.query.getall.impl.GetAllUsersUseCaseImpl;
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
@EnableAspectJAutoProxy(proxyTargetClass = true)
@Import({HandlerExecutionDecorator.class, HandlerExecutionAspect.class})
class ApplicationServiceComponentScanConfigurationTestIT {

  @MockitoBean private Validator validator;

  @Autowired private EmailServiceImpl emailServiceImpl;

  @Autowired private UserServiceImpl userServiceImpl;

  @Autowired private OutboxServiceImpl outboxServiceImpl;

  @Autowired private InboxServiceImpl inboxServiceImpl;

  @Autowired private IdempotencyAsynchronousServiceImpl idempotencyAsynchronousServiceImpl;

  @Autowired private IdempotencySynchronousServiceImpl idempotencySynchronousServiceImpl;

  @Autowired private GetBlockedRulesUseCaseImpl getBlockedRulesUseCaseImpl;

  @Autowired private CreateUserUseCaseImpl createUserUseCaseImpl;

  @Autowired private DeleteUserUseCaseImpl deleteUserUseCaseImpl;

  @Autowired private UserExistsUseCaseImpl userExistsUseCaseImpl;

  @Autowired private FindUserByUserIdUseCaseImpl findUserByUserIdUseCaseImpl;

  @Autowired private GetAllUsersUseCaseImpl getAllUsersUseCaseImpl;

  @Autowired private PatchUserUseCaseImpl patchUserUseCaseImpl;

  @Autowired private UpdateUserUseCaseImpl updateUserUseCaseImpl;

  @Autowired private RetryOutboxUseCaseImpl retryOutboxUseCaseImpl;

  @Autowired private PersistInboxUseCaseImpl persistInboxUseCaseImpl;

  @Autowired private RetryInboxUseCaseImpl retryInboxUseCaseImpl;

  @MockitoBean private EmailConfigurationPort emailConfigurationPort;

  @MockitoBean private UserRepositoryReadPort userRepositoryReadPort;

  @MockitoBean private UserRepositoryWritePort userRepositoryWritePort;

  @MockitoBean
  private IdempotencyAsynchronousRepositoryPort idempotencyAsynchronousRepositoryPort;

  @MockitoBean private IdempotencySynchronousRepositoryPort idempotencySynchronousRepositoryPort;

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
    Assertions.assertThat(emailServiceImpl).isNotNull();
    Assertions.assertThat(userServiceImpl).isNotNull();
    Assertions.assertThat(outboxServiceImpl).isNotNull();
    Assertions.assertThat(inboxServiceImpl).isNotNull();
    Assertions.assertThat(idempotencyAsynchronousServiceImpl).isNotNull();
    Assertions.assertThat(idempotencySynchronousServiceImpl).isNotNull();
    Assertions.assertThat(getBlockedRulesUseCaseImpl).isNotNull();
    Assertions.assertThat(createUserUseCaseImpl).isNotNull();
    Assertions.assertThat(deleteUserUseCaseImpl).isNotNull();
    Assertions.assertThat(userExistsUseCaseImpl).isNotNull();
    Assertions.assertThat(findUserByUserIdUseCaseImpl).isNotNull();
    Assertions.assertThat(getAllUsersUseCaseImpl).isNotNull();
    Assertions.assertThat(patchUserUseCaseImpl).isNotNull();
    Assertions.assertThat(updateUserUseCaseImpl).isNotNull();
    Assertions.assertThat(retryOutboxUseCaseImpl).isNotNull();
    Assertions.assertThat(persistInboxUseCaseImpl).isNotNull();
    Assertions.assertThat(retryInboxUseCaseImpl).isNotNull();
    Assertions.assertThat(AopUtils.isAopProxy(retryInboxUseCaseImpl)).isTrue();
  }
}
