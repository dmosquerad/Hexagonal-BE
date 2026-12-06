package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.user;

import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.application.model.command.user.DeleteUserCommand;
import com.architecture.hexagonal.application.model.command.user.PatchUserCommand;
import com.architecture.hexagonal.application.model.command.user.UpdateUserCommand;
import com.architecture.hexagonal.application.model.query.user.FindUserByUserIdQuery;
import com.architecture.hexagonal.application.model.query.user.GetUsersFilteredQuery;
import com.architecture.hexagonal.application.model.query.user.UserExistsQuery;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserCreateDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserPatchDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserUpdateDto;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationVo;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.config.MapstructConfig;
import java.util.UUID;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapstructConfig.class)
public interface UserRequestDtoMapper {

  CreateUserCommand toCreateUserCommand(UserCreateDto userCreateDto);

  @Mapping(source = "userUuid", target = "userId")
  @Mapping(source = "userPatchDto.name", target = "name")
  @Mapping(source = "userPatchDto.email", target = "email")
  PatchUserCommand toPatchUserCommand(UUID userUuid, UserPatchDto userPatchDto);

  @Mapping(source = "userUuid", target = "userId")
  @Mapping(source = "userUpdateDto.name", target = "name")
  @Mapping(source = "userUpdateDto.email", target = "email")
  UpdateUserCommand toUpdateUserCommand(UUID userUuid, UserUpdateDto userUpdateDto);

  @Mapping(source = "userUuid", target = "userId")
  DeleteUserCommand toDeleteUserCommand(UUID userUuid);

  @Mapping(source = "userUuid", target = "userId")
  FindUserByUserIdQuery toFindUserByUserIdQuery(UUID userUuid);

  @Mapping(source = "paginationVo", target = "pagination")
  GetUsersFilteredQuery toGetAllUserQuery(
      final String host, final Boolean blockEmail, final PaginationVo paginationVo);

  @Mapping(source = "userUuid", target = "userId")
  UserExistsQuery toUserExistsQuery(UUID userUuid);
}
