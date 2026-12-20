package com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.adapter;

import com.architecture.hexagonal.contract.outbound.event.rabbitmq.model.UserDeleted;
import com.architecture.hexagonal.domain.databuilder.model.event.user.UserDeletedEventTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.time.TestTime;
import com.architecture.hexagonal.domain.model.event.user.UserDeletedEvent;
import com.architecture.hexagonal.domain.port.out.repository.outbox.OutboxRepositoryWritePort;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.databuilder.message.MessageHeaderTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.databuilder.message.UserDataTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.databuilder.message.UserDeletedTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.mapper.user.PayloadMapper;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.mapper.user.UserEventMessageMapper;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.sender.CircuitBreakingRabbitMqMessageSender;
import java.time.Clock;
import java.time.OffsetDateTime;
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
class UserDeletedEventPublisherTest {

  @Mock private ApplicationEventPublisher publisher;
  @Mock private CircuitBreakingRabbitMqMessageSender messageSender;
  @Mock private PayloadMapper payloadMapper;
  @Mock private OutboxRepositoryWritePort outboxRepositoryWritePort;

  @Spy private UserEventMessageMapper mapper = Mappers.getMapper(UserEventMessageMapper.class);

  @Spy private Clock clock = TestTime.FIXED_CLOCK;

  private UserDeletedEventPublisher userDeletedEventHandler;

  @BeforeEach
  void setUp() {
    userDeletedEventHandler =
        new UserDeletedEventPublisher(
            publisher, mapper, clock, messageSender, payloadMapper, outboxRepositoryWritePort);
  }

  @Test
  void deletedHandlerShouldPublishUserDeletedMessage() {
    final UserDeletedEvent event =
        UserDeletedEventTestDataBuilder.builder().build().userDeletedEvent();

    userDeletedEventHandler.publish(event);

    final ArgumentCaptor<UserDeleted> captor = ArgumentCaptor.forClass(UserDeleted.class);
    Mockito.verify(publisher).publishEvent(captor.capture());
    Assertions.assertThat(captor.getValue().getMessageHeader().getMessageId()).isNotNull();
    final UserDeleted expected =
        UserDeletedTestDataBuilder.builder()
            .messageHeader(
                MessageHeaderTestDataBuilder.builder()
                    .messageId(captor.getValue().getMessageHeader().getMessageId())
                    .messageDate(OffsetDateTime.now(TestTime.FIXED_CLOCK))
                    .build()
                    .messageHeader())
            .userData(
                UserDataTestDataBuilder.builder()
                    .userId(event.userId().toString())
                    .build()
                    .userData())
            .build()
            .userDeleted();

    Assertions.assertThat(captor.getValue()).usingRecursiveComparison().isEqualTo(expected);
  }
}
