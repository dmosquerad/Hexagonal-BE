package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.adapter.user;

import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserCreateDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserPatchDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserResponseDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserUpdateDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UsersResponseDto;
import java.util.UUID;

public interface UserControllerAdapter {

  UsersResponseDto getAllUsers(String host, Boolean blockEmail, Integer page, Integer size);

  UserResponseDto createUser(UserCreateDto userCreateDto);

  UserResponseDto getUserByUuid(UUID userUuid);

  UserResponseDto deleteUserByUuid(UUID userUuid);

  UserResponseDto updateUserByUuid(UUID userUuid, UserUpdateDto userUpdateDto);

  UserResponseDto patchUserByUuid(UUID userUuid, UserPatchDto userPatchDto);

  void headUserByUuid(UUID userUuid);
}
