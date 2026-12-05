package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.adapter.user;

import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.application.model.command.user.DeleteUserCommand;
import com.architecture.hexagonal.application.model.command.user.PatchUserCommand;
import com.architecture.hexagonal.application.model.command.user.UpdateUserCommand;
import com.architecture.hexagonal.application.model.query.user.FindUserByUserIdQuery;
import com.architecture.hexagonal.application.model.query.user.GetUsersFilteredQuery;
import com.architecture.hexagonal.application.model.query.user.UserExistsQuery;
import com.architecture.hexagonal.application.usecase.user.command.create.CreateUserUseCase;
import com.architecture.hexagonal.application.usecase.user.command.delete.DeleteUserUseCase;
import com.architecture.hexagonal.application.usecase.user.command.patch.PatchUserUseCase;
import com.architecture.hexagonal.application.usecase.user.command.update.UpdateUserUseCase;
import com.architecture.hexagonal.application.usecase.user.query.exists.UserExistsUseCase;
import com.architecture.hexagonal.application.usecase.user.query.findbyid.FindUserByUserIdUseCase;
import com.architecture.hexagonal.application.usecase.user.query.getall.GetAllUsersUseCase;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserCreateDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserPatchDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserResponseDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserUpdateDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UsersResponseDto;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationVo;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.config.RestClockConfig;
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
public class UserControllerAdapterImpl implements UserControllerAdapter {

  private final CreateUserUseCase createUserUseCase;

  private final DeleteUserUseCase deleteUserUseCase;

  private final UpdateUserUseCase updateUserUseCase;

  private final PatchUserUseCase patchUserUseCase;

  private final FindUserByUserIdUseCase findUserByUserIdUseCase;

  private final UserExistsUseCase userExistsUseCase;

  private final GetAllUsersUseCase getAllUsersUseCase;

  private final CreateUserCommandDtoMapper createUserCommandDtoMapper;

  private final DeleteUserCommandDtoMapper deleteUserCommandDtoMapper;

  private final UpdateUserCommandDtoMapper updateUserCommandDtoMapper;

  private final PatchUserCommandDtoMapper patchUserCommandDtoMapper;

  private final FindUserByUserIdQueryDtoMapper findUserByUserIdQueryDtoMapper;

  private final UserExistsQueryDtoMapper userExistsQueryDtoMapper;

  private final GetAllUserQueryDtoMapper getAllUserQueryDtoMapper;

  private final UserResponseDtoMapper userResponseDtoMapper;

  private final UsersResponseDtoMapper usersResponseDtoMapper;

  @Qualifier(RestClockConfig.REST_CLOCK)
  private final Clock clock;

  @Override
  public UsersResponseDto getAllUsers(
      final String host, final Boolean blockEmail, final Integer page, final Integer size) {
    final GetUsersFilteredQuery query =
        getAllUserQueryDtoMapper.toGetAllUserQuery(
            host, blockEmail, PaginationVo.builder().page(page).size(size).build());
    return usersResponseDtoMapper.toUsersResponseDto(
        getAllUsersUseCase.query(query), OffsetDateTime.now(clock));
  }

  @Override
  public UserResponseDto createUser(final UserCreateDto userCreateDto) {
    final CreateUserCommand command = createUserCommandDtoMapper.toCreateUserCommand(userCreateDto);
    return userResponseDtoMapper.toUserResponseDto(
        createUserUseCase.execute(command), OffsetDateTime.now(clock));
  }

  @Override
  public UserResponseDto getUserByUuid(final UUID userUuid) {
    final FindUserByUserIdQuery query =
        findUserByUserIdQueryDtoMapper.toFindUserByUserIdQuery(userUuid);
    return userResponseDtoMapper.toUserResponseDto(
        findUserByUserIdUseCase.query(query), OffsetDateTime.now(clock));
  }

  @Override
  public UserResponseDto deleteUserByUuid(final UUID userUuid) {
    final DeleteUserCommand command = deleteUserCommandDtoMapper.toDeleteUserCommand(userUuid);
    return userResponseDtoMapper.toUserResponseDto(
        deleteUserUseCase.execute(command), OffsetDateTime.now(clock));
  }

  @Override
  public UserResponseDto updateUserByUuid(final UUID userUuid, final UserUpdateDto userUpdateDto) {
    final UpdateUserCommand command =
        updateUserCommandDtoMapper.toUpdateUserCommand(userUuid, userUpdateDto);
    return userResponseDtoMapper.toUserResponseDto(
        updateUserUseCase.execute(command), OffsetDateTime.now(clock));
  }

  @Override
  public UserResponseDto patchUserByUuid(final UUID userUuid, final UserPatchDto userPatchDto) {
    final PatchUserCommand command =
        patchUserCommandDtoMapper.toPatchUserCommand(userUuid, userPatchDto);
    return userResponseDtoMapper.toUserResponseDto(
        patchUserUseCase.execute(command), OffsetDateTime.now(clock));
  }

  @Override
  public void headUserByUuid(final UUID userUuid) {
    final UserExistsQuery query = userExistsQueryDtoMapper.toUserExistsQuery(userUuid);
    userExistsUseCase.query(query);
  }
}
