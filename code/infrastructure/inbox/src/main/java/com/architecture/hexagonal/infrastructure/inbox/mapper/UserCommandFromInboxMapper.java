package com.architecture.hexagonal.infrastructure.inbox.mapper;

import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.application.model.command.user.DeleteUserCommand;
import com.architecture.hexagonal.application.model.command.user.UpdateUserCommand;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserCreatedData;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserDeletedData;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserUpdatedData;
import com.architecture.hexagonal.infrastructure.inbox.mapper.config.MapstructConfig;
import com.architecture.hexagonal.infrastructure.inbox.mapper.converter.EmailVoConverter;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapstructConfig.class, uses = EmailVoConverter.class)
public interface UserCommandFromInboxMapper {

  @Mapping(target = ".", source = "userCreatedData")
  @Mapping(
      target = "email",
      source = "userCreatedData.email",
      qualifiedByName = EmailVoConverter.TO_EMAIL_VO)
  CreateUserCommand toCreateUserCommand(UserCreatedData userCreatedData);

  @Mapping(target = ".", source = "userUpdatedData")
  @Mapping(
      target = "email",
      source = "userUpdatedData.email",
      qualifiedByName = EmailVoConverter.TO_EMAIL_VO)
  UpdateUserCommand toUpdateUserCommand(UserUpdatedData userUpdatedData);

  @Mapping(target = ".", source = "userDeletedData")
  DeleteUserCommand toDeleteUserCommand(UserDeletedData userDeletedData);
}
