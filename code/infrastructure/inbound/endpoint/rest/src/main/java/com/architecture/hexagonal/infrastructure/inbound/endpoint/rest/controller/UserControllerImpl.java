package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.controller;

import com.architecture.hexagonal.application.usecase.user.command.create.CreateUserUseCase;
import com.architecture.hexagonal.application.usecase.user.command.delete.DeleteUserUseCase;
import com.architecture.hexagonal.application.usecase.user.command.patch.PatchUserUseCase;
import com.architecture.hexagonal.application.usecase.user.command.update.UpdateUserUseCase;
import com.architecture.hexagonal.application.usecase.user.query.exists.UserExistsUseCase;
import com.architecture.hexagonal.application.usecase.user.query.findbyid.FindUserByUserIdUseCase;
import com.architecture.hexagonal.application.usecase.user.query.getall.GetAllUsersUseCase;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.controller.UsersApi;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.ResponsePaginationDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserCreateDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserPatchDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserResponseDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserUpdateDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UsersResponseDto;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationResultVo;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationVo;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.config.RestClockConfig;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.user.*;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.user.FindUserByUserIdQueryDtoMapper;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UserControllerImpl implements UsersApi {

  private final CreateUserUseCase createUserUseCase;

  private final DeleteUserUseCase deleteUserUseCase;

  private final UpdateUserUseCase updateUserUseCase;

  private final PatchUserUseCase patchUserUseCase;

  private final FindUserByUserIdUseCase findUserByUserIdUseCase;

  private final UserExistsUseCase userExistsUseCase;

  private final GetAllUsersUseCase getAllUsersUseCase;

  private final UserReadDtoMapper userReadDtoMapper;

  private final CreateUserCommandDtoMapper createUserCommandDtoMapper;

  private final DeleteUserCommandDtoMapper deleteUserCommandDtoMapper;

  private final UpdateUserCommandDtoMapper updateUserCommandDtoMapper;

  private final PatchUserCommandDtoMapper patchUserCommandDtoMapper;

  private final FindUserByUserIdQueryDtoMapper findUserByUserIdQueryDtoMapper;

  private final UserExistsQueryDtoMapper userExistsQueryDtoMapper;

  private final GetAllUserQueryDtoMapper getAllUserQueryDtoMapper;

  @Qualifier(RestClockConfig.REST_CLOCK)
  private final Clock clock;

  @Override
  public ResponseEntity<UsersResponseDto> getAllUsers(
      final String host, final Boolean blockEmail, final Integer page, final Integer size) {
    final var query =
        getAllUserQueryDtoMapper.toGetAllUserQuery(
            host, blockEmail, PaginationVo.builder().page(page).size(size).build());
    return ResponseEntity.ok(buildUsersResponse(getAllUsersUseCase.query(query)));
  }

  @Override
  public ResponseEntity<UserResponseDto> createUser(final UserCreateDto userCreateDto) {
    final var command = createUserCommandDtoMapper.toCreateUserCommand(userCreateDto);
    return ResponseEntity.ok(buildUserResponse(createUserUseCase.execute(command)));
  }

  @Override
  public ResponseEntity<UserResponseDto> getUserByUuid(final UUID userUuid) {
    final var query = findUserByUserIdQueryDtoMapper.toFindUserByUserIdQuery(userUuid);
    return ResponseEntity.ok(buildUserResponse(findUserByUserIdUseCase.query(query)));
  }

  @Override
  public ResponseEntity<UserResponseDto> deleteUserByUuid(final UUID userUuid) {
    final var command = deleteUserCommandDtoMapper.toDeleteUserCommand(userUuid);
    return ResponseEntity.ok(buildUserResponse(deleteUserUseCase.execute(command)));
  }

  @Override
  public ResponseEntity<UserResponseDto> updateUserByUuid(
      final UUID userUuid, final UserUpdateDto userUpdateDto) {
    final var command = updateUserCommandDtoMapper.toUpdateUserCommand(userUuid, userUpdateDto);
    return ResponseEntity.ok(buildUserResponse(updateUserUseCase.execute(command)));
  }

  @Override
  public ResponseEntity<UserResponseDto> patchUserByUuid(
      final UUID userUuid, final UserPatchDto userPatchDto) {
    final var command = patchUserCommandDtoMapper.toPatchUserCommand(userUuid, userPatchDto);
    return ResponseEntity.ok(buildUserResponse(patchUserUseCase.execute(command)));
  }

  @Override
  public ResponseEntity<Void> headUserByUuid(final UUID userUuid) {
    final var query = userExistsQueryDtoMapper.toUserExistsQuery(userUuid);
    userExistsUseCase.query(query);
    return ResponseEntity.ok().build();
  }

  private UserResponseDto buildUserResponse(final User user) {
    final UserResponseDto userResponseDto = new UserResponseDto();
    userResponseDto.setDate(OffsetDateTime.now(clock));
    userResponseDto.setStatus(HttpStatus.OK.value());
    userResponseDto.setData(userReadDtoMapper.toUserReadDto(user));
    return userResponseDto;
  }

  private UsersResponseDto buildUsersResponse(final PaginationResultVo<User> pageResult) {
    final UsersResponseDto usersResponseDto = new UsersResponseDto();
    usersResponseDto.setDate(OffsetDateTime.now(clock));
    usersResponseDto.setStatus(HttpStatus.OK.value());
    usersResponseDto.setPagination(
        new ResponsePaginationDto()
            .page(pageResult.page())
            .size(pageResult.size())
            .totalElements(pageResult.totalElements())
            .totalPages(pageResult.totalPages()));
    usersResponseDto.setData(
        pageResult.data().stream().map(userReadDtoMapper::toUserReadDto).toList());
    return usersResponseDto;
  }
}
