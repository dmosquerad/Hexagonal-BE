package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.controller.user;

import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.controller.UsersApi;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserCreateDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserPatchDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserResponseDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserUpdateDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UsersResponseDto;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.adapter.user.UserControllerAdapter;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UserControllerImpl implements UsersApi {

  private final UserControllerAdapter userControllerAdapter;

  @Override
  public ResponseEntity<UsersResponseDto> getAllUsers(
      final String host, final Boolean blockEmail, final Integer page, final Integer size) {
    return ResponseEntity.ok(userControllerAdapter.getAllUsers(host, blockEmail, page, size));
  }

  @Override
  public ResponseEntity<UserResponseDto> createUser(final UserCreateDto userCreateDto) {
    return ResponseEntity.ok(userControllerAdapter.createUser(userCreateDto));
  }

  @Override
  public ResponseEntity<UserResponseDto> getUserByUuid(final UUID userUuid) {
    return ResponseEntity.ok(userControllerAdapter.getUserByUuid(userUuid));
  }

  @Override
  public ResponseEntity<UserResponseDto> deleteUserByUuid(final UUID userUuid) {
    return ResponseEntity.ok(userControllerAdapter.deleteUserByUuid(userUuid));
  }

  @Override
  public ResponseEntity<UserResponseDto> updateUserByUuid(
      final UUID userUuid, final UserUpdateDto userUpdateDto) {
    return ResponseEntity.ok(userControllerAdapter.updateUserByUuid(userUuid, userUpdateDto));
  }

  @Override
  public ResponseEntity<UserResponseDto> patchUserByUuid(
      final UUID userUuid, final UserPatchDto userPatchDto) {
    return ResponseEntity.ok(userControllerAdapter.patchUserByUuid(userUuid, userPatchDto));
  }

  @Override
  public ResponseEntity<Void> headUserByUuid(final UUID userUuid) {
    userControllerAdapter.headUserByUuid(userUuid);
    return ResponseEntity.ok().build();
  }
}
