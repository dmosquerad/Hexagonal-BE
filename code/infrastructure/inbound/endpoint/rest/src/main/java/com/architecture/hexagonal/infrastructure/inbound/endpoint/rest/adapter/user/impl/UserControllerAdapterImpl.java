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
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.CreateUser200ResponseDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.CreateUserRequestDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.GetAllUsers200ResponseDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.PatchUserByUuidRequestDto;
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

  private final ProcessIdempotentSynchronousUseCaseImpl<
          CreateUserRequestDto, CreateUser200ResponseDto>
      createUserIdempotentUseCase;

  private final ProcessIdempotentSynchronousUseCaseImpl<
          PatchUserByUuidRequestDto, CreateUser200ResponseDto>
      patchUserIdempotentUseCase;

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

  public GetAllUsers200ResponseDto getAllUsers(
      final String host, final Boolean blockEmail, final Integer page, final Integer size) {
    final GetUsersFilteredQuery query =
        userRequestDtoMapper.toGetAllUserQuery(
            host, blockEmail, PaginationVo.builder().page(page).size(size).build());
    return userResponseDtoMapper.toGetAllUsers200ResponseDto(
        getAllUsersUseCaseImpl.query(query), OffsetDateTime.now(clock));
  }

  public CreateUser200ResponseDto createUser(final CreateUserRequestDto userCreateRequestDto) {
    final CreateUserCommand command =
        userRequestDtoMapper.toCreateUserCommand(userCreateRequestDto);
    return userResponseDtoMapper.toCreateUser200ResponseDto(
        createUserUseCaseImpl.execute(command), OffsetDateTime.now(clock));
  }

  public CreateUser200ResponseDto createUser(
      final CreateUserRequestDto userCreateRequestDto, final UUID idempotencyKey) {
    if (Objects.nonNull(idempotencyKey)) {
      return createUserIdempotentUseCase
          .execute(
              ExecuteIdempotentSynchronousCommand
                  .<CreateUserRequestDto, CreateUser200ResponseDto>builder()
                  .requestSnapshot(
                      IdempotencyRequest.<CreateUserRequestDto>builder()
                          .idempotencyId(idempotencyKey)
                          .method(httpServletRequest.getMethod())
                          .path(httpServletRequest.getRequestURI())
                          .body(userCreateRequestDto)
                          .build())
                  .action(() -> createUser(userCreateRequestDto))
                  .resultType(CreateUser200ResponseDto.class)
                  .build())
          .orElseGet(CreateUser200ResponseDto::new);
    }
    return createUser(userCreateRequestDto);
  }

  public CreateUser200ResponseDto getUserByUuid(final UUID userUuid) {
    final FindUserByUserIdQuery query = userRequestDtoMapper.toFindUserByUserIdQuery(userUuid);
    return userResponseDtoMapper.toCreateUser200ResponseDto(
        findUserByUserIdUseCaseImpl.query(query), OffsetDateTime.now(clock));
  }

  public CreateUser200ResponseDto deleteUserByUuid(final UUID userUuid) {
    final DeleteUserCommand command = userRequestDtoMapper.toDeleteUserCommand(userUuid);
    return userResponseDtoMapper.toCreateUser200ResponseDto(
        deleteUserUseCaseImpl.execute(command), OffsetDateTime.now(clock));
  }

  public CreateUser200ResponseDto updateUserByUuid(
      final UUID userUuid, final CreateUserRequestDto userUpdateRequestDto) {
    final UpdateUserCommand command =
        userRequestDtoMapper.toUpdateUserCommand(userUuid, userUpdateRequestDto);
    return userResponseDtoMapper.toCreateUser200ResponseDto(
        updateUserUseCaseImpl.execute(command), OffsetDateTime.now(clock));
  }

  public CreateUser200ResponseDto patchUserByUuid(
      final UUID userUuid, final PatchUserByUuidRequestDto userPatchRequestDto) {
    return patchUserByUuid(userUuid, userPatchRequestDto, null);
  }

  public CreateUser200ResponseDto patchUserByUuid(
      final UUID userUuid,
      final PatchUserByUuidRequestDto userPatchRequestDto,
      final UUID idempotencyKey) {
    if (Objects.nonNull(idempotencyKey)) {
      return patchUserIdempotentUseCase
          .execute(
              ExecuteIdempotentSynchronousCommand
                  .<PatchUserByUuidRequestDto, CreateUser200ResponseDto>builder()
                  .requestSnapshot(
                      IdempotencyRequest.<PatchUserByUuidRequestDto>builder()
                          .idempotencyId(idempotencyKey)
                          .method(httpServletRequest.getMethod())
                          .path(httpServletRequest.getRequestURI())
                          .body(userPatchRequestDto)
                          .build())
                  .action(() -> patchUserByUuid(userUuid, userPatchRequestDto))
                  .resultType(CreateUser200ResponseDto.class)
                  .build())
          .orElseGet(CreateUser200ResponseDto::new);
    }

    final PatchUserCommand command =
        userRequestDtoMapper.toPatchUserCommand(userUuid, userPatchRequestDto);
    return userResponseDtoMapper.toCreateUser200ResponseDto(
        patchUserUseCaseImpl.execute(command), OffsetDateTime.now(clock));
  }

  public void headUserByUuid(final UUID userUuid) {
    final UserExistsQuery query = userRequestDtoMapper.toUserExistsQuery(userUuid);
    userExistsUseCaseImpl.query(query);
  }
}
