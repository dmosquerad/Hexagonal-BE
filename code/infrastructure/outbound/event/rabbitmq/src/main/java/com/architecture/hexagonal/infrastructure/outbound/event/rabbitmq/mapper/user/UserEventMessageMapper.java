package com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.mapper.user;

import com.architecture.hexagonal.contract.outbound.event.rabbitmq.model.UserCreated;
import com.architecture.hexagonal.contract.outbound.event.rabbitmq.model.UserDeleted;
import com.architecture.hexagonal.contract.outbound.event.rabbitmq.model.UserUpdated;
import com.architecture.hexagonal.domain.model.event.user.UserCreatedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserDeletedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserUpdatedEvent;
import com.architecture.hexagonal.domain.model.vo.payload.MessageHeaderVo;
import com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.mapper.config.MapstructConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapstructConfig.class)
public interface UserEventMessageMapper {

  @Mapping(source = "event", target = "userData")
  @Mapping(target = "messageHeader.messageId", source = "messageHeader.messageId")
  @Mapping(
      target = "messageHeader.messageDate",
      source = "messageHeader.messageDate.offsetDateTime")
  UserCreated toUserCreated(UserCreatedEvent event, MessageHeaderVo messageHeader);

  @Mapping(source = "event", target = "userData")
  @Mapping(target = "messageHeader.messageId", source = "messageHeader.messageId")
  @Mapping(
      target = "messageHeader.messageDate",
      source = "messageHeader.messageDate.offsetDateTime")
  UserUpdated toUserUpdated(UserUpdatedEvent event, MessageHeaderVo messageHeader);

  @Mapping(source = "event", target = "userData")
  @Mapping(target = "messageHeader.messageId", source = "messageHeader.messageId")
  @Mapping(
      target = "messageHeader.messageDate",
      source = "messageHeader.messageDate.offsetDateTime")
  UserDeleted toUserDeleted(UserDeletedEvent event, MessageHeaderVo messageHeader);
}
