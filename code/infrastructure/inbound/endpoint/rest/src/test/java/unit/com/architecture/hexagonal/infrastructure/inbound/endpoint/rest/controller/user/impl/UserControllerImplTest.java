package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.controller.user.impl;

import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.CreateUser200ResponseDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.CreateUserRequestDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.GetAllUsers200ResponseDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.PatchUserByUuidRequestDto;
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
    final GetAllUsers200ResponseDto adapterResponse = new GetAllUsers200ResponseDto();
    Mockito.when(userControllerAdapterImpl.getAllUsers(host, blockEmail, page, size))
        .thenReturn(adapterResponse);

    final ResponseEntity<GetAllUsers200ResponseDto> response =
        userControllerImpl.getAllUsers(host, blockEmail, page, size, null);

    Assertions.assertThat(response).isEqualTo(ResponseEntity.ok(adapterResponse));
    Mockito.verify(userControllerAdapterImpl).getAllUsers(host, blockEmail, page, size);
  }

  @Test
  void createUserShouldDelegateRequestAndIdempotencyKeyToAdapter() {
    final UUID idempotencyKey = UUID.fromString("00000000-0000-0000-0000-000000000041");
    final CreateUserRequestDto request = new CreateUserRequestDto();
    final CreateUser200ResponseDto adapterResponse = new CreateUser200ResponseDto();
    Mockito.when(userControllerAdapterImpl.createUser(request, idempotencyKey))
        .thenReturn(adapterResponse);

    final ResponseEntity<CreateUser200ResponseDto> response =
        userControllerImpl.createUser(request, idempotencyKey, null);

    Assertions.assertThat(response).isEqualTo(ResponseEntity.ok(adapterResponse));
    Mockito.verify(userControllerAdapterImpl).createUser(request, idempotencyKey);
  }

  @Test
  void getUserByUuidShouldReturnAdapterResponse() {
    final UUID userUuid = UUID.fromString("00000000-0000-0000-0000-000000000042");
    final CreateUser200ResponseDto adapterResponse = new CreateUser200ResponseDto();
    Mockito.when(userControllerAdapterImpl.getUserByUuid(userUuid)).thenReturn(adapterResponse);

    final ResponseEntity<CreateUser200ResponseDto> response =
        userControllerImpl.getUserByUuid(userUuid, null);

    Assertions.assertThat(response).isEqualTo(ResponseEntity.ok(adapterResponse));
    Mockito.verify(userControllerAdapterImpl).getUserByUuid(userUuid);
  }

  @Test
  void deleteUserByUuidShouldReturnAdapterResponse() {
    final UUID userUuid = UUID.fromString("00000000-0000-0000-0000-000000000043");
    final CreateUser200ResponseDto adapterResponse = new CreateUser200ResponseDto();
    Mockito.when(userControllerAdapterImpl.deleteUserByUuid(userUuid)).thenReturn(adapterResponse);

    final ResponseEntity<CreateUser200ResponseDto> response =
        userControllerImpl.deleteUserByUuid(userUuid, null);

    Assertions.assertThat(response).isEqualTo(ResponseEntity.ok(adapterResponse));
    Mockito.verify(userControllerAdapterImpl).deleteUserByUuid(userUuid);
  }

  @Test
  void updateUserByUuidShouldDelegateRequestToAdapter() {
    final UUID userUuid = UUID.fromString("00000000-0000-0000-0000-000000000044");
    final CreateUserRequestDto request = new CreateUserRequestDto();
    final CreateUser200ResponseDto adapterResponse = new CreateUser200ResponseDto();
    Mockito.when(userControllerAdapterImpl.updateUserByUuid(userUuid, request))
        .thenReturn(adapterResponse);

    final ResponseEntity<CreateUser200ResponseDto> response =
        userControllerImpl.updateUserByUuid(userUuid, request, null);

    Assertions.assertThat(response).isEqualTo(ResponseEntity.ok(adapterResponse));
    Mockito.verify(userControllerAdapterImpl).updateUserByUuid(userUuid, request);
  }

  @Test
  void patchUserByUuidShouldDelegateRequestAndIdempotencyKeyToAdapter() {
    final UUID userUuid = UUID.fromString("00000000-0000-0000-0000-000000000045");
    final UUID idempotencyKey = UUID.fromString("00000000-0000-0000-0000-000000000046");
    final PatchUserByUuidRequestDto request = new PatchUserByUuidRequestDto();
    final CreateUser200ResponseDto adapterResponse = new CreateUser200ResponseDto();
    Mockito.when(userControllerAdapterImpl.patchUserByUuid(userUuid, request, idempotencyKey))
        .thenReturn(adapterResponse);

    final ResponseEntity<CreateUser200ResponseDto> response =
        userControllerImpl.patchUserByUuid(userUuid, request, idempotencyKey, null);

    Assertions.assertThat(response).isEqualTo(ResponseEntity.ok(adapterResponse));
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
