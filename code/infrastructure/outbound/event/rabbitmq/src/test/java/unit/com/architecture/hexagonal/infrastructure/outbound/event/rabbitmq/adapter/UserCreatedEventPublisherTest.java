package com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.adapter;

import com.architecture.hexagonal.contract.outbound.event.rabbitmq.model.UserCreated;
import com.architecture.hexagonal.domain.databuilder.model.event.user.UserCreatedEventTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.time.TestTime;
import com.architecture.hexagonal.domain.model.event.user.UserCreatedEvent;
import com.architecture.hexagonal.domain.port.out.event.EventPublisher;
import com.architecture.hexagonal.domain.port.out.repository.outbox.OutboxRepositoryWritePort;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.databuilder.message.MessageHeaderTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.databuilder.message.UserCreatedTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.databuilder.message.UserDataTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.mapper.user.PayloadMapper;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.mapper.user.UserEventMessageMapper;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.sender.CircuitBreakingRabbitMqMessageSender;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.function.Consumer;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
class UserCreatedEventPublisherTest {

  @Mock private ApplicationEventPublisher publisher;
  @Mock private CircuitBreakingRabbitMqMessageSender messageSender;
  @Mock private PayloadMapper payloadMapper;
  @Mock private OutboxRepositoryWritePort outboxRepositoryWritePort;

  @Spy private UserEventMessageMapper mapper = Mappers.getMapper(UserEventMessageMapper.class);

  @Spy private Clock clock = TestTime.FIXED_CLOCK;

  private UserCreatedEventPublisher userCreatedEventHandler;

  @BeforeEach
  void setUp() {
    userCreatedEventHandler =
        new UserCreatedEventPublisher(
            publisher, mapper, clock, messageSender, payloadMapper, outboxRepositoryWritePort);
  }

  @Test
  void createdHandlerShouldPublishUserCreatedMessage() {
    final UserCreatedEvent event =
        UserCreatedEventTestDataBuilder.builder().build().userCreatedEvent();

    userCreatedEventHandler.publish(event);

    final ArgumentCaptor<UserCreated> captor = ArgumentCaptor.forClass(UserCreated.class);
    Mockito.verify(publisher).publishEvent(captor.capture());
    Assertions.assertThat(captor.getValue().getMessageHeader().getMessageId()).isNotNull();
    final UserCreated expected =
        UserCreatedTestDataBuilder.builder()
            .messageHeader(
                MessageHeaderTestDataBuilder.builder()
                    .messageId(captor.getValue().getMessageHeader().getMessageId())
                    .messageDate(OffsetDateTime.now(TestTime.FIXED_CLOCK))
                    .build()
                    .messageHeader())
            .userData(
                UserDataTestDataBuilder.builder()
                    .userId(event.userId().toString())
                    .description(event.description())
                    .build()
                    .userData())
            .build()
            .userCreated();

    Assertions.assertThat(captor.getValue()).usingRecursiveComparison().isEqualTo(expected);
  }

  @Test
  void consumerAcceptShouldDelegateToPublish() {
    final EventPublisher<UserCreatedEvent> eventPublisher = userCreatedEventHandler;
    final Consumer<UserCreatedEvent> consumer = eventPublisher;
    final UserCreatedEvent event =
        UserCreatedEventTestDataBuilder.builder().build().userCreatedEvent();

    consumer.accept(event);

    Mockito.verify(publisher).publishEvent(Mockito.any(UserCreated.class));
  }
}
