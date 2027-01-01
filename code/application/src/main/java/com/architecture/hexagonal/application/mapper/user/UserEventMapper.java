package com.architecture.hexagonal.application.mapper.user;

import com.architecture.hexagonal.application.mapper.config.MapstructConfig;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.model.event.user.UserCreatedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserDeletedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserUpdatedEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapstructConfig.class)
public interface UserEventMapper {

  @Mapping(target = "email", source = "email.email")
  UserCreatedEvent toUserCreatedEvent(User user);

  @Mapping(target = "email", source = "email.email")
  UserUpdatedEvent toUserUpdatedEvent(User user);

  @Mapping(target = "email", source = "email.email")
  UserDeletedEvent toUserDeletedEvent(User user);
}
