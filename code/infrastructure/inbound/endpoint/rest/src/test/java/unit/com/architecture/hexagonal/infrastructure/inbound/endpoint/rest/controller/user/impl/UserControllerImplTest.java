package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.controller.user.impl;

import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserCreateDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserPatchDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserResponseDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserUpdateDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UsersResponseDto;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.adapter.user.impl.UserControllerAdapterImpl;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class UserControllerImplTest {

  @Mock private UserControllerAdapterImpl userControllerAdapterImpl;
  private UserControllerImpl userControllerImpl;

  @BeforeEach
  void setUp() {
    userControllerImpl = new UserControllerImpl(userControllerAdapterImpl);
  }

  @Test
  void getAllUsersShouldReturnAdapterResponse() {
    final String host = "example.com";
    final Boolean blockEmail = true;
    final Integer page = 2;
    final Integer size = 25;
    final UsersResponseDto responseDto = new UsersResponseDto();
    Mockito.when(userControllerAdapterImpl.getAllUsers(host, blockEmail, page, size))
        .thenReturn(responseDto);

    final ResponseEntity<UsersResponseDto> response =
        userControllerImpl.getAllUsers(null, host, blockEmail, page, size);

    Assertions.assertThat(response).isEqualTo(ResponseEntity.ok(responseDto));
    Mockito.verify(userControllerAdapterImpl).getAllUsers(host, blockEmail, page, size);
  }

  @Test
  void createUserShouldDelegateIdempotencyKeyToAdapter() {
    final UUID idempotencyKey = UUID.fromString("00000000-0000-0000-0000-000000000041");
    final UserCreateDto request = new UserCreateDto();
    final UserResponseDto responseDto = new UserResponseDto();
    Mockito.when(userControllerAdapterImpl.createUser(request, idempotencyKey))
        .thenReturn(responseDto);

    final ResponseEntity<UserResponseDto> response =
        userControllerImpl.createUser(request, null, idempotencyKey);

    Assertions.assertThat(response).isEqualTo(ResponseEntity.ok(responseDto));
    Mockito.verify(userControllerAdapterImpl).createUser(request, idempotencyKey);
  }

  @Test
  void createUserShouldReturnAdapterResponseWithoutIdempotencyKey() {
    final UserCreateDto request = new UserCreateDto();
    final UserResponseDto responseDto = new UserResponseDto();
    Mockito.when(userControllerAdapterImpl.createUser(request, null)).thenReturn(responseDto);

    final ResponseEntity<UserResponseDto> response =
        userControllerImpl.createUser(request, null, null);

    Assertions.assertThat(response).isEqualTo(ResponseEntity.ok(responseDto));
    Mockito.verify(userControllerAdapterImpl).createUser(request, null);
  }

  @Test
  void getUserByUuidShouldReturnAdapterResponse() {
    final UUID userUuid = UUID.fromString("00000000-0000-0000-0000-000000000042");
    final UserResponseDto responseDto = new UserResponseDto();
    Mockito.when(userControllerAdapterImpl.getUserByUuid(userUuid)).thenReturn(responseDto);

    final ResponseEntity<UserResponseDto> response =
        userControllerImpl.getUserByUuid(userUuid, null);

    Assertions.assertThat(response).isEqualTo(ResponseEntity.ok(responseDto));
    Mockito.verify(userControllerAdapterImpl).getUserByUuid(userUuid);
  }

  @Test
  void deleteUserByUuidShouldReturnAdapterResponse() {
    final UUID userUuid = UUID.fromString("00000000-0000-0000-0000-000000000043");
    final UserResponseDto responseDto = new UserResponseDto();
    Mockito.when(userControllerAdapterImpl.deleteUserByUuid(userUuid)).thenReturn(responseDto);

    final ResponseEntity<UserResponseDto> response =
        userControllerImpl.deleteUserByUuid(userUuid, null);

    Assertions.assertThat(response).isEqualTo(ResponseEntity.ok(responseDto));
    Mockito.verify(userControllerAdapterImpl).deleteUserByUuid(userUuid);
  }

  @Test
  void updateUserByUuidShouldReturnAdapterResponse() {
    final UUID userUuid = UUID.fromString("00000000-0000-0000-0000-000000000044");
    final UserUpdateDto request = new UserUpdateDto();
    final UserResponseDto responseDto = new UserResponseDto();
    Mockito.when(userControllerAdapterImpl.updateUserByUuid(userUuid, request))
        .thenReturn(responseDto);

    final ResponseEntity<UserResponseDto> response =
        userControllerImpl.updateUserByUuid(userUuid, request, null);

    Assertions.assertThat(response).isEqualTo(ResponseEntity.ok(responseDto));
    Mockito.verify(userControllerAdapterImpl).updateUserByUuid(userUuid, request);
  }

  @Test
  void patchUserByUuidShouldReturnAdapterResponse() {
    final UUID userUuid = UUID.fromString("00000000-0000-0000-0000-000000000045");
    final UUID idempotencyKey = UUID.fromString("00000000-0000-0000-0000-000000000046");
    final UserPatchDto request = new UserPatchDto();
    final UserResponseDto responseDto = new UserResponseDto();
    Mockito.when(userControllerAdapterImpl.patchUserByUuid(userUuid, request, idempotencyKey))
        .thenReturn(responseDto);

    final ResponseEntity<UserResponseDto> response =
        userControllerImpl.patchUserByUuid(userUuid, request, null, idempotencyKey);

    Assertions.assertThat(response).isEqualTo(ResponseEntity.ok(responseDto));
    Mockito.verify(userControllerAdapterImpl).patchUserByUuid(userUuid, request, idempotencyKey);
  }

  @Test
  void headUserByUuidShouldReturnOkAfterAdapterCall() {
    final UUID userUuid = UUID.fromString("00000000-0000-0000-0000-000000000047");

    final ResponseEntity<Void> response = userControllerImpl.headUserByUuid(userUuid, null);

    Assertions.assertThat(response).isEqualTo(ResponseEntity.ok().build());
    Mockito.verify(userControllerAdapterImpl).headUserByUuid(userUuid);
  }
}
