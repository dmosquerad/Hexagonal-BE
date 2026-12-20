package com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.adapter;

import com.architecture.hexagonal.contract.outbound.event.rabbitmq.model.UserCreated;
import com.architecture.hexagonal.contract.outbound.event.rabbitmq.naming.router.UserEventsProducerBinding;
import com.architecture.hexagonal.domain.model.entity.outbox.Outbox;
import com.architecture.hexagonal.domain.model.event.user.UserCreatedEvent;
import com.architecture.hexagonal.domain.model.vo.payload.ActionType;
import com.architecture.hexagonal.domain.model.vo.payload.AggregateTypeVo;
import com.architecture.hexagonal.domain.model.vo.payload.MessageHeaderVo;
import com.architecture.hexagonal.domain.model.vo.payload.StatusVo;
import com.architecture.hexagonal.domain.model.vo.time.factory.DateVoFactory;
import com.architecture.hexagonal.domain.port.out.event.EventPublisher;
import com.architecture.hexagonal.domain.port.out.repository.outbox.OutboxRepositoryWritePort;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.config.RabbitMqClockConfig.RabbitMqBeanNaming;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.mapper.user.PayloadMapper;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.mapper.user.UserEventMessageMapper;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.sender.CircuitBreakingRabbitMqMessageSender;
import java.time.Clock;
import java.util.UUID;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class UserCreatedEventPublisher implements EventPublisher<UserCreatedEvent> {

  private final ApplicationEventPublisher applicationEventPublisher;
  private final UserEventMessageMapper userEventMessageMapper;

  @Qualifier(RabbitMqBeanNaming.RABBIT_MQ_CLOCK)
  private final Clock clock;

  private final CircuitBreakingRabbitMqMessageSender circuitBreakingRabbitMqMessageSender;
  private final PayloadMapper payloadMapper;
  private final OutboxRepositoryWritePort outboxRepositoryWritePort;

  @Override
  public void publish(final @NonNull UserCreatedEvent userCreatedEvent) {
    final MessageHeaderVo messageHeaderVo =
        MessageHeaderVo.builder()
            .messageDate(DateVoFactory.now(clock))
            .messageId(UUID.randomUUID())
            .build();
    applicationEventPublisher.publishEvent(
        userEventMessageMapper.toUserCreated(userCreatedEvent, messageHeaderVo));
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public boolean publishUserCreated(final UserCreated payload) {
    if (circuitBreakingRabbitMqMessageSender.send(
        UserEventsProducerBinding.PUBLISH_USER_CREATED_OUT_0.getBindingName(), payload)) {
      return true;
    }
    outboxRepositoryWritePort.upsertByEventIdentity(
        Outbox.builder()
            .aggregateId(payload.getUserData().getUserId())
            .aggregateType(AggregateTypeVo.USER)
            .action(ActionType.UserActionType.USER_CREATED.getActionType())
            .status(StatusVo.PENDING)
            .payload(payloadMapper.toPayload(payload))
            .createdAt(DateVoFactory.from(payload.getMessageHeader().getMessageDate()))
            .build());
    return false;
  }
}
