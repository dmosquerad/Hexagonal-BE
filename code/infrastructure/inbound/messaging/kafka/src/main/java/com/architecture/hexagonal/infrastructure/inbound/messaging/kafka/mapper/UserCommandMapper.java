package com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.mapper;

import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.application.model.command.user.DeleteUserCommand;
import com.architecture.hexagonal.application.model.command.user.UpdateUserCommand;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserCreatedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserDeletedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserUpdatedPayload;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.mapper.config.MapstructConfig;
import com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.mapper.converter.EmailVoConverter;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapstructConfig.class, uses = EmailVoConverter.class)
public interface UserCommandMapper {

  @Mapping(target = ".", source = "data_")
  @Mapping(target = "email", source = "data_.email", qualifiedByName = EmailVoConverter.TO_EMAIL_VO)
  CreateUserCommand toCreateUserCommand(UserCreatedPayload userCreated);

  @Mapping(target = ".", source = "data_")
  @Mapping(target = "email", source = "data_.email", qualifiedByName = EmailVoConverter.TO_EMAIL_VO)
  UpdateUserCommand toUpdateUserCommand(UserUpdatedPayload userUpdated);

  @Mapping(target = ".", source = "data_")
  DeleteUserCommand toDeleteUserCommand(UserDeletedPayload userDeleted);
}
