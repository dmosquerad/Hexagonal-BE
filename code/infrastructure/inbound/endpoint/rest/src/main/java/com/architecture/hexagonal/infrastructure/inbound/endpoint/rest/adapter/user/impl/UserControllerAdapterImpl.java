package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.adapter.user.impl;

import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.application.model.command.user.DeleteUserCommand;
import com.architecture.hexagonal.application.model.command.user.PatchUserCommand;
import com.architecture.hexagonal.application.model.command.user.UpdateUserCommand;
import com.architecture.hexagonal.application.model.query.user.FindUserByUserIdQuery;
import com.architecture.hexagonal.application.model.query.user.GetUsersFilteredQuery;
import com.architecture.hexagonal.application.model.query.user.UserExistsQuery;
import com.architecture.hexagonal.application.usecase.user.command.create.impl.CreateUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.delete.impl.DeleteUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.patch.impl.PatchUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.update.impl.UpdateUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.query.exists.impl.UserExistsUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.query.findbyid.impl.FindUserByUserIdUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.query.getall.impl.GetAllUsersUseCaseImpl;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserCreateDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserPatchDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserResponseDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserUpdateDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UsersResponseDto;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationVo;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.config.RestClockConfig.RestBeanNaming;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.user.*;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.user.FindUserByUserIdQueryDtoMapper;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserControllerAdapterImpl {

  private final CreateUserUseCaseImpl createUserUseCaseImpl;

  private final DeleteUserUseCaseImpl deleteUserUseCaseImpl;

  private final UpdateUserUseCaseImpl updateUserUseCaseImpl;

  private final PatchUserUseCaseImpl patchUserUseCaseImpl;

  private final FindUserByUserIdUseCaseImpl findUserByUserIdUseCaseImpl;

  private final UserExistsUseCaseImpl userExistsUseCaseImpl;

  private final GetAllUsersUseCaseImpl getAllUsersUseCaseImpl;

  private final CreateUserCommandDtoMapper createUserCommandDtoMapper;

  private final DeleteUserCommandDtoMapper deleteUserCommandDtoMapper;

  private final UpdateUserCommandDtoMapper updateUserCommandDtoMapper;

  private final PatchUserCommandDtoMapper patchUserCommandDtoMapper;

  private final FindUserByUserIdQueryDtoMapper findUserByUserIdQueryDtoMapper;

  private final UserExistsQueryDtoMapper userExistsQueryDtoMapper;

  private final GetAllUserQueryDtoMapper getAllUserQueryDtoMapper;

  private final UserResponseDtoMapper userResponseDtoMapper;

  private final UsersResponseDtoMapper usersResponseDtoMapper;

  @Qualifier(RestBeanNaming.REST_CLOCK)
  private final Clock clock;

  public UsersResponseDto getAllUsers(
      final String host, final Boolean blockEmail, final Integer page, final Integer size) {
    final GetUsersFilteredQuery query =
        getAllUserQueryDtoMapper.toGetAllUserQuery(
            host, blockEmail, PaginationVo.builder().page(page).size(size).build());
    return usersResponseDtoMapper.toUsersResponseDto(
        getAllUsersUseCaseImpl.query(query), OffsetDateTime.now(clock));
  }

  public UserResponseDto createUser(final UserCreateDto userCreateDto) {
    final CreateUserCommand command = createUserCommandDtoMapper.toCreateUserCommand(userCreateDto);
    return userResponseDtoMapper.toUserResponseDto(
        createUserUseCaseImpl.execute(command), OffsetDateTime.now(clock));
  }

  public UserResponseDto getUserByUuid(final UUID userUuid) {
    final FindUserByUserIdQuery query =
        findUserByUserIdQueryDtoMapper.toFindUserByUserIdQuery(userUuid);
    return userResponseDtoMapper.toUserResponseDto(
        findUserByUserIdUseCaseImpl.query(query), OffsetDateTime.now(clock));
  }

  public UserResponseDto deleteUserByUuid(final UUID userUuid) {
    final DeleteUserCommand command = deleteUserCommandDtoMapper.toDeleteUserCommand(userUuid);
    return userResponseDtoMapper.toUserResponseDto(
        deleteUserUseCaseImpl.execute(command), OffsetDateTime.now(clock));
  }

  public UserResponseDto updateUserByUuid(final UUID userUuid, final UserUpdateDto userUpdateDto) {
    final UpdateUserCommand command =
        updateUserCommandDtoMapper.toUpdateUserCommand(userUuid, userUpdateDto);
    return userResponseDtoMapper.toUserResponseDto(
        updateUserUseCaseImpl.execute(command), OffsetDateTime.now(clock));
  }

  public UserResponseDto patchUserByUuid(final UUID userUuid, final UserPatchDto userPatchDto) {
    final PatchUserCommand command =
        patchUserCommandDtoMapper.toPatchUserCommand(userUuid, userPatchDto);
    return userResponseDtoMapper.toUserResponseDto(
        patchUserUseCaseImpl.execute(command), OffsetDateTime.now(clock));
  }

  public void headUserByUuid(final UUID userUuid) {
    final UserExistsQuery query = userExistsQueryDtoMapper.toUserExistsQuery(userUuid);
    userExistsUseCaseImpl.query(query);
  }
}
