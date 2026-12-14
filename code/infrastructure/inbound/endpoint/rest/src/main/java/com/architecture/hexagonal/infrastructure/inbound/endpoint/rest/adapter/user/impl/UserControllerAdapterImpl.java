package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.adapter.user.impl;

import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentSynchronousCommand;
import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.application.model.command.user.DeleteUserCommand;
import com.architecture.hexagonal.application.model.command.user.PatchUserCommand;
import com.architecture.hexagonal.application.model.command.user.UpdateUserCommand;
import com.architecture.hexagonal.application.model.query.user.FindUserByUserIdQuery;
import com.architecture.hexagonal.application.model.query.user.GetUsersFilteredQuery;
import com.architecture.hexagonal.application.model.query.user.UserExistsQuery;
import com.architecture.hexagonal.application.usecase.idempotency.process.impl.ProcessIdempotentSynchronousUseCaseImpl;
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
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationVo;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.config.RestClockConfig.RestBeanNaming;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.user.*;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserControllerAdapterImpl {

  private final CreateUserUseCaseImpl createUserUseCaseImpl;

  private final ProcessIdempotentSynchronousUseCaseImpl<UserResponseDto>
      processIdempotentSynchronousUseCaseImpl;

  private final DeleteUserUseCaseImpl deleteUserUseCaseImpl;

  private final UpdateUserUseCaseImpl updateUserUseCaseImpl;

  private final PatchUserUseCaseImpl patchUserUseCaseImpl;

  private final FindUserByUserIdUseCaseImpl findUserByUserIdUseCaseImpl;

  private final UserExistsUseCaseImpl userExistsUseCaseImpl;

  private final GetAllUsersUseCaseImpl getAllUsersUseCaseImpl;

  private final UserRequestDtoMapper userRequestDtoMapper;
  private final UserResponseDtoMapper userResponseDtoMapper;

  private final HttpServletRequest httpServletRequest;

  @Qualifier(RestBeanNaming.REST_CLOCK)
  private final Clock clock;

  public UsersResponseDto getAllUsers(
      final String host, final Boolean blockEmail, final Integer page, final Integer size) {
    final GetUsersFilteredQuery query =
        userRequestDtoMapper.toGetAllUserQuery(
            host, blockEmail, PaginationVo.builder().page(page).size(size).build());
    return userResponseDtoMapper.toUsersResponseDto(
        getAllUsersUseCaseImpl.query(query), OffsetDateTime.now(clock));
  }

  public UserResponseDto createUser(final UserCreateDto userCreateDto) {
    final CreateUserCommand command = userRequestDtoMapper.toCreateUserCommand(userCreateDto);
    return userResponseDtoMapper.toUserResponseDto(
        createUserUseCaseImpl.execute(command), OffsetDateTime.now(clock));
  }

  public UserResponseDto createUser(final UserCreateDto userCreateDto, final UUID idempotencyKey) {
    if (Objects.nonNull(idempotencyKey)) {
      return processIdempotentSynchronousUseCaseImpl.execute(
          ExecuteIdempotentSynchronousCommand.<UserResponseDto>builder()
              .requestSnapshot(
                  IdempotencyRequest.builder()
                      .idempotencyId(idempotencyKey)
                      .method(httpServletRequest.getMethod())
                      .path(getRequestPath())
                      .body(
                          IdempotencyRequest.RequestBody.builder()
                              .email(userCreateDto.getEmail())
                              .name(userCreateDto.getName())
                              .build())
                      .build())
              .action(() -> createUser(userCreateDto))
              .resultType(UserResponseDto.class)
              .build());
    }
    return createUser(userCreateDto);
  }

  public UserResponseDto getUserByUuid(final UUID userUuid) {
    final FindUserByUserIdQuery query = userRequestDtoMapper.toFindUserByUserIdQuery(userUuid);
    return userResponseDtoMapper.toUserResponseDto(
        findUserByUserIdUseCaseImpl.query(query), OffsetDateTime.now(clock));
  }

  public UserResponseDto deleteUserByUuid(final UUID userUuid) {
    final DeleteUserCommand command = userRequestDtoMapper.toDeleteUserCommand(userUuid);
    return userResponseDtoMapper.toUserResponseDto(
        deleteUserUseCaseImpl.execute(command), OffsetDateTime.now(clock));
  }

  public UserResponseDto updateUserByUuid(final UUID userUuid, final UserUpdateDto userUpdateDto) {
    final UpdateUserCommand command =
        userRequestDtoMapper.toUpdateUserCommand(userUuid, userUpdateDto);
    return userResponseDtoMapper.toUserResponseDto(
        updateUserUseCaseImpl.execute(command), OffsetDateTime.now(clock));
  }

  public UserResponseDto patchUserByUuid(final UUID userUuid, final UserPatchDto userPatchDto) {
    return patchUserByUuid(userUuid, userPatchDto, null);
  }

  public UserResponseDto patchUserByUuid(
      final UUID userUuid, final UserPatchDto userPatchDto, final UUID idempotencyKey) {
    if (Objects.nonNull(idempotencyKey)) {
      return processIdempotentSynchronousUseCaseImpl.execute(
          ExecuteIdempotentSynchronousCommand.<UserResponseDto>builder()
              .requestSnapshot(
                  IdempotencyRequest.builder()
                      .idempotencyId(idempotencyKey)
                      .method(httpServletRequest.getMethod())
                      .path(getRequestPath())
                      .body(
                          IdempotencyRequest.RequestBody.builder()
                              .email(userPatchDto.getEmail())
                              .name(userPatchDto.getName())
                              .build())
                      .build())
              .action(() -> patchUserByUuid(userUuid, userPatchDto))
              .resultType(UserResponseDto.class)
              .build());
    }

    final PatchUserCommand command =
        userRequestDtoMapper.toPatchUserCommand(userUuid, userPatchDto);
    return userResponseDtoMapper.toUserResponseDto(
        patchUserUseCaseImpl.execute(command), OffsetDateTime.now(clock));
  }

  private String getRequestPath() {
    final String requestUri = httpServletRequest.getRequestURI();
    return requestUri.substring(httpServletRequest.getContextPath().length());
  }

  public void headUserByUuid(final UUID userUuid) {
    final UserExistsQuery query = userRequestDtoMapper.toUserExistsQuery(userUuid);
    userExistsUseCaseImpl.query(query);
  }
}
