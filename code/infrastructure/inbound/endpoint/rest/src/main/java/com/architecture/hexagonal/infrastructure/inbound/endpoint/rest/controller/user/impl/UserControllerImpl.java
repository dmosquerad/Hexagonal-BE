package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.controller.user.impl;

import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentSynchronousCommand;
import com.architecture.hexagonal.application.usecase.idempotency.process.impl.ProcessIdempotentSynchronousUseCaseImpl;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.controller.UsersApi;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserCreateDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserPatchDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserResponseDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserUpdateDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UsersResponseDto;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.adapter.user.impl.UserControllerAdapterImpl;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UserControllerImpl implements UsersApi {

  private final UserControllerAdapterImpl userControllerAdapterImpl;
  private final ProcessIdempotentSynchronousUseCaseImpl processIdempotentSynchronousUseCaseImpl;

  @Override
  public ResponseEntity<UsersResponseDto> getAllUsers(
      final String host, final Boolean blockEmail, final Integer page, final Integer size) {
    return ResponseEntity.ok(userControllerAdapterImpl.getAllUsers(host, blockEmail, page, size));
  }

  @Override
  public ResponseEntity<UserResponseDto> createUser(
      final UserCreateDto userCreateDto, final UUID idempotencyKey) {
    if (Objects.nonNull(idempotencyKey)) {
      final UserResponseDto response =
          UserResponseDto.class.cast(
              processIdempotentSynchronousUseCaseImpl.execute(
                  ExecuteIdempotentSynchronousCommand.<UserResponseDto>builder()
                      .idempotencyId(idempotencyKey)
                      .action(() -> userControllerAdapterImpl.createUser(userCreateDto))
                      .resultType(UserResponseDto.class)
                      .build()));
      return ResponseEntity.ok(response);
    }
    return ResponseEntity.ok(userControllerAdapterImpl.createUser(userCreateDto));
  }

  @Override
  public ResponseEntity<UserResponseDto> getUserByUuid(final UUID userUuid) {
    return ResponseEntity.ok(userControllerAdapterImpl.getUserByUuid(userUuid));
  }

  @Override
  public ResponseEntity<UserResponseDto> deleteUserByUuid(final UUID userUuid) {
    return ResponseEntity.ok(userControllerAdapterImpl.deleteUserByUuid(userUuid));
  }

  @Override
  public ResponseEntity<UserResponseDto> updateUserByUuid(
      final UUID userUuid, final UserUpdateDto userUpdateDto) {
    return ResponseEntity.ok(userControllerAdapterImpl.updateUserByUuid(userUuid, userUpdateDto));
  }

  @Override
  public ResponseEntity<UserResponseDto> patchUserByUuid(
      final UUID userUuid, final UserPatchDto userPatchDto) {
    return ResponseEntity.ok(userControllerAdapterImpl.patchUserByUuid(userUuid, userPatchDto));
  }

  @Override
  public ResponseEntity<Void> headUserByUuid(final UUID userUuid) {
    userControllerAdapterImpl.headUserByUuid(userUuid);
    return ResponseEntity.ok().build();
  }
}
