package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.controller.user.impl;

import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.controller.UsersApi;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.CreateUser200ResponseDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.CreateUserRequestDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.GetAllUsers200ResponseDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.PatchUserByUuidRequestDto;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.adapter.user.impl.UserControllerAdapterImpl;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UserControllerImpl implements UsersApi {

  private final UserControllerAdapterImpl userControllerAdapterImpl;

  @Override
  @Bulkhead(name = "get-all-users", configuration = "rest", type = Bulkhead.Type.SEMAPHORE)
  @RateLimiter(name = "get-all-users", configuration = "rest", permits = 1)
  public ResponseEntity<GetAllUsers200ResponseDto> getAllUsers(
      final String host,
      final Boolean blockEmail,
      final Integer page,
      final Integer size,
      final String traceId) {
    return ResponseEntity.ok(userControllerAdapterImpl.getAllUsers(host, blockEmail, page, size));
  }

  @Override
  @Bulkhead(name = "create-user", configuration = "rest", type = Bulkhead.Type.SEMAPHORE)
  @RateLimiter(name = "create-user", configuration = "rest", permits = 1)
  public ResponseEntity<CreateUser200ResponseDto> createUser(
      final CreateUserRequestDto userCreateRequestDto,
      final UUID idempotencyKey,
      final String traceId) {
    return ResponseEntity.ok(
        userControllerAdapterImpl.createUser(userCreateRequestDto, idempotencyKey));
  }

  @Override
  @Bulkhead(name = "get-user-by-uuid", configuration = "rest", type = Bulkhead.Type.SEMAPHORE)
  @RateLimiter(name = "get-user-by-uuid", configuration = "rest", permits = 1)
  public ResponseEntity<CreateUser200ResponseDto> getUserByUuid(
      final UUID userUuid, final String traceId) {
    return ResponseEntity.ok(userControllerAdapterImpl.getUserByUuid(userUuid));
  }

  @Override
  @Bulkhead(name = "delete-user-by-uuid", configuration = "rest", type = Bulkhead.Type.SEMAPHORE)
  @RateLimiter(name = "delete-user-by-uuid", configuration = "rest", permits = 1)
  public ResponseEntity<CreateUser200ResponseDto> deleteUserByUuid(
      final UUID userUuid, final String traceId) {
    return ResponseEntity.ok(userControllerAdapterImpl.deleteUserByUuid(userUuid));
  }

  @Override
  @Bulkhead(name = "update-user-by-uuid", configuration = "rest", type = Bulkhead.Type.SEMAPHORE)
  @RateLimiter(name = "update-user-by-uuid", configuration = "rest", permits = 1)
  public ResponseEntity<CreateUser200ResponseDto> updateUserByUuid(
      final UUID userUuid, final CreateUserRequestDto userUpdateRequestDto, final String traceId) {
    return ResponseEntity.ok(
        userControllerAdapterImpl.updateUserByUuid(userUuid, userUpdateRequestDto));
  }

  @Override
  @Bulkhead(name = "patch-user-by-uuid", configuration = "rest", type = Bulkhead.Type.SEMAPHORE)
  @RateLimiter(name = "patch-user-by-uuid", configuration = "rest", permits = 1)
  public ResponseEntity<CreateUser200ResponseDto> patchUserByUuid(
      final UUID userUuid,
      final PatchUserByUuidRequestDto userPatchRequestDto,
      final UUID idempotencyKey,
      final String traceId) {
    return ResponseEntity.ok(
        userControllerAdapterImpl.patchUserByUuid(userUuid, userPatchRequestDto, idempotencyKey));
  }

  @Override
  @Bulkhead(name = "head-user-by-uuid", configuration = "rest", type = Bulkhead.Type.SEMAPHORE)
  @RateLimiter(name = "head-user-by-uuid", configuration = "rest", permits = 1)
  public ResponseEntity<Void> headUserByUuid(final UUID userUuid, final String traceId) {
    userControllerAdapterImpl.headUserByUuid(userUuid);
    return ResponseEntity.ok().build();
  }
}
