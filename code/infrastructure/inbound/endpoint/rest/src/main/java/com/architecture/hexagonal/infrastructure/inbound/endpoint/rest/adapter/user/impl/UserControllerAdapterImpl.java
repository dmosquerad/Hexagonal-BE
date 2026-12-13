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
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequestSnapshot;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationVo;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.config.RestClockConfig.RestBeanNaming;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.user.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class UserControllerAdapterImpl {

  private final CreateUserUseCaseImpl createUserUseCaseImpl;

  private final ProcessIdempotentSynchronousUseCaseImpl processIdempotentSynchronousUseCaseImpl;

  private final DeleteUserUseCaseImpl deleteUserUseCaseImpl;

  private final UpdateUserUseCaseImpl updateUserUseCaseImpl;

  private final PatchUserUseCaseImpl patchUserUseCaseImpl;

  private final FindUserByUserIdUseCaseImpl findUserByUserIdUseCaseImpl;

  private final UserExistsUseCaseImpl userExistsUseCaseImpl;

  private final GetAllUsersUseCaseImpl getAllUsersUseCaseImpl;

  private final UserRequestDtoMapper userRequestDtoMapper;
  private final UserResponseDtoMapper userResponseDtoMapper;
  private final ObjectMapper objectMapper;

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
      return UserResponseDto.class.cast(
          processIdempotentSynchronousUseCaseImpl.execute(
              ExecuteIdempotentSynchronousCommand.<UserResponseDto>builder()
                  .idempotencyId(idempotencyKey)
                  .requestFingerprint(requestFingerprint(userCreateDto))
                  .requestSnapshot(requestSnapshot(userCreateDto))
                  .action(() -> createUser(userCreateDto))
                  .resultType(UserResponseDto.class)
                  .build()));
    }
    return createUser(userCreateDto);
  }

  private IdempotencyRequestSnapshot requestSnapshot(final UserCreateDto userCreateDto) {
    try {
      return new IdempotencyRequestSnapshot(
          "POST", "/users", objectMapper.writeValueAsString(userCreateDto));
    } catch (final JacksonException failure) {
      throw new IllegalStateException("Could not serialize idempotency request snapshot", failure);
    }
  }

  private String requestFingerprint(final UserCreateDto userCreateDto) {
    try {
      final MessageDigest digest = MessageDigest.getInstance("SHA-256");
      updateDigest(digest, "POST /users");
      updateDigest(digest, userCreateDto.getEmail());
      updateDigest(digest, userCreateDto.getName());
      return HexFormat.of().formatHex(digest.digest());
    } catch (final NoSuchAlgorithmException failure) {
      throw new IllegalStateException("SHA-256 is not available", failure);
    }
  }

  private void updateDigest(final MessageDigest digest, final String value) {
    if (value == null) {
      digest.update((byte) 0);
      return;
    }
    digest.update((byte) 1);
    final byte[] valueBytes = value.getBytes(StandardCharsets.UTF_8);
    digest.update(ByteBuffer.allocate(Integer.BYTES).putInt(valueBytes.length).array());
    digest.update(valueBytes);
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
    final PatchUserCommand command =
        userRequestDtoMapper.toPatchUserCommand(userUuid, userPatchDto);
    return userResponseDtoMapper.toUserResponseDto(
        patchUserUseCaseImpl.execute(command), OffsetDateTime.now(clock));
  }

  public void headUserByUuid(final UUID userUuid) {
    final UserExistsQuery query = userRequestDtoMapper.toUserExistsQuery(userUuid);
    userExistsUseCaseImpl.query(query);
  }
}
