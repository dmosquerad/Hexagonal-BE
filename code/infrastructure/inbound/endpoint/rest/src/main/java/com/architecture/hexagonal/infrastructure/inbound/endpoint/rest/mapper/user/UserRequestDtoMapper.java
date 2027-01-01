package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.user;

import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.application.model.command.user.DeleteUserCommand;
import com.architecture.hexagonal.application.model.command.user.PatchUserCommand;
import com.architecture.hexagonal.application.model.command.user.UpdateUserCommand;
import com.architecture.hexagonal.application.model.query.user.FindUserByUserIdQuery;
import com.architecture.hexagonal.application.model.query.user.GetUsersFilteredQuery;
import com.architecture.hexagonal.application.model.query.user.UserExistsQuery;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.CreateUserRequestDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.PatchUserByUuidRequestDto;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationVo;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.config.MapstructConfig;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.converter.EmailConverter;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.converter.PatchFieldConverter;
import java.util.UUID;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
    config = MapstructConfig.class,
    uses = {PatchFieldConverter.class, EmailConverter.class})
public interface UserRequestDtoMapper {

  @Mapping(
      source = "userCreateRequestDto.email",
      target = "email",
      qualifiedByName = EmailConverter.TO_EMAIL_VO)
  CreateUserCommand toCreateUserCommand(CreateUserRequestDto userCreateRequestDto);

  @Mapping(source = "userUuid", target = "userId")
  @Mapping(
      source = "userPatchRequestDto.name",
      target = "name",
      qualifiedByName = PatchFieldConverter.TO_PATCH_FIELD)
  @Mapping(
      source = "userPatchRequestDto.email",
      target = "email",
      qualifiedByName = EmailConverter.TO_PATCH_EMAIL_VO)
  @Mapping(
      source = "userPatchRequestDto.description",
      target = "description",
      qualifiedByName = PatchFieldConverter.TO_PATCH_FIELD)
  PatchUserCommand toPatchUserCommand(UUID userUuid, PatchUserByUuidRequestDto userPatchRequestDto);

  @Mapping(source = "userUuid", target = "userId")
  @Mapping(source = "userCreateRequestDto.name", target = "name")
  @Mapping(
      source = "userCreateRequestDto.email",
      target = "email",
      qualifiedByName = EmailConverter.TO_EMAIL_VO)
  @Mapping(source = "userCreateRequestDto.description", target = "description")
  UpdateUserCommand toUpdateUserCommand(UUID userUuid, CreateUserRequestDto userCreateRequestDto);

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
