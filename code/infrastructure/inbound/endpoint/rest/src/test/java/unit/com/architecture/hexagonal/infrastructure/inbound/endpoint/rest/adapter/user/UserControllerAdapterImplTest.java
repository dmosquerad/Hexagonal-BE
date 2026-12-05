package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.adapter.user;

import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.application.model.command.user.DeleteUserCommand;
import com.architecture.hexagonal.application.model.command.user.PatchUserCommand;
import com.architecture.hexagonal.application.model.command.user.UpdateUserCommand;
import com.architecture.hexagonal.application.model.query.user.FindUserByUserIdQuery;
import com.architecture.hexagonal.application.model.query.user.GetUsersFilteredQuery;
import com.architecture.hexagonal.application.model.query.user.UserExistsQuery;
import com.architecture.hexagonal.application.usecase.user.command.create.CreateUserUseCase;
import com.architecture.hexagonal.application.usecase.user.command.delete.DeleteUserUseCase;
import com.architecture.hexagonal.application.usecase.user.command.patch.PatchUserUseCase;
import com.architecture.hexagonal.application.usecase.user.command.update.UpdateUserUseCase;
import com.architecture.hexagonal.application.usecase.user.query.exists.UserExistsUseCase;
import com.architecture.hexagonal.application.usecase.user.query.findbyid.FindUserByUserIdUseCase;
import com.architecture.hexagonal.application.usecase.user.query.getall.GetAllUsersUseCase;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.ResponsePaginationDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserCreateDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserResponseDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UsersResponseDto;
import com.architecture.hexagonal.domain.databuilder.model.entity.user.UserTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.pagination.PaginationVoTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.time.TestTime;
import com.architecture.hexagonal.domain.exception.DomainException;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.exception.InvalidValueException;
import com.architecture.hexagonal.domain.exception.ResourceNotFoundException;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.model.vo.exception.FailureType;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationResultVo;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto.UserCreateDtoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto.UserPatchDtoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto.UserReadDtoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto.UserResponseDtoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto.UserUpdateDtoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto.UsersResponseDtoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.user.*;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.user.FindUserByUserIdQueryDtoMapper;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Collections;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class UserControllerAdapterImplTest {

  @InjectMocks UserControllerAdapterImpl userControllerImpl;

  @Mock CreateUserUseCase createUserUseCase;
  @Mock DeleteUserUseCase deleteUserUseCase;
  @Mock UpdateUserUseCase updateUserUseCase;
  @Mock PatchUserUseCase patchUserUseCase;
  @Mock FindUserByUserIdUseCase findUserByUserIdUseCase;
  @Mock UserExistsUseCase userExistsUseCase;
  @Mock GetAllUsersUseCase getAllUsersUseCase;

  @Mock UserResponseDtoMapper userResponseDtoMapper;
  @Mock UsersResponseDtoMapper usersResponseDtoMapper;

  @Spy Clock clock = TestTime.FIXED_CLOCK;

  @Spy
  CreateUserCommandDtoMapper createUserCommandDtoMapper =
      Mappers.getMapper(CreateUserCommandDtoMapper.class);

  @Spy
  DeleteUserCommandDtoMapper deleteUserCommandDtoMapper =
      Mappers.getMapper(DeleteUserCommandDtoMapper.class);

  @Spy
  UpdateUserCommandDtoMapper updateUserCommandDtoMapper =
      Mappers.getMapper(UpdateUserCommandDtoMapper.class);

  @Spy
  PatchUserCommandDtoMapper patchUserCommandDtoMapper =
      Mappers.getMapper(PatchUserCommandDtoMapper.class);

  @Spy
  FindUserByUserIdQueryDtoMapper findUserByUserIdQueryDtoMapper =
      Mappers.getMapper(FindUserByUserIdQueryDtoMapper.class);

  @Spy
  UserExistsQueryDtoMapper userExistsQueryDtoMapper =
      Mappers.getMapper(UserExistsQueryDtoMapper.class);

  @Spy
  GetAllUserQueryDtoMapper getAllUserQueryDtoMapper =
      Mappers.getMapper(GetAllUserQueryDtoMapper.class);

  @Test
  void getAllUsersShouldReturnOkWhenUsersExist() {
    final User user = UserTestDataBuilder.builder().build().user();

    final String host = "";
    final Boolean blockEmail = false;
    final Integer page = 0;
    final Integer size = 100;
    final int totalPages = 1;
    final long totalElements = 1L;

    Mockito.when(getAllUsersUseCase.query(Mockito.any(GetUsersFilteredQuery.class)))
        .thenReturn(
            PaginationResultVo.<User>builder()
                .data(Collections.singletonList(user))
                .page(page)
                .size(size)
                .totalElements(totalElements)
                .totalPages(totalPages)
                .build());

    final UsersResponseDto expectedBody =
        UsersResponseDtoTestDataBuilder.builder().build().usersResponseDto();
    expectedBody.setPagination(
        new ResponsePaginationDto()
            .page(page)
            .size(size)
            .totalElements(totalElements)
            .totalPages(totalPages));
    final UsersResponseDto responseExpected = expectedBody;
    Mockito.when(
            usersResponseDtoMapper.toUsersResponseDto(
                Mockito.any(), Mockito.any(OffsetDateTime.class)))
        .thenReturn(responseExpected);

    final UsersResponseDto response = userControllerImpl.getAllUsers(host, blockEmail, page, size);

    AssertionsForClassTypes.assertThat(response)
        .usingRecursiveComparison()
        .isEqualTo(responseExpected);

    Mockito.verify(getAllUserQueryDtoMapper)
        .toGetAllUserQuery(
            host,
            blockEmail,
            PaginationVoTestDataBuilder.builder().page(page).size(size).build().paginationVo());
    Mockito.verify(getAllUsersUseCase).query(Mockito.any(GetUsersFilteredQuery.class));
    Mockito.verify(usersResponseDtoMapper)
        .toUsersResponseDto(
            Mockito.<PaginationResultVo<User>>any(),
            Mockito.eq(OffsetDateTime.now(TestTime.FIXED_CLOCK)));
    Mockito.verify(clock).instant();
  }

  @Test
  void createUserShouldReturnOkWhenRequestIsValid() {
    final User user = UserTestDataBuilder.builder().build().user();
    final UserCreateDto createUserDto =
        UserCreateDtoTestDataBuilder.builder().build().userCreateDto();

    Mockito.when(createUserUseCase.execute(Mockito.any(CreateUserCommand.class))).thenReturn(user);

    final UserResponseDto responseExpected =
        UserResponseDtoTestDataBuilder.builder().build().userResponseDto();
    Mockito.when(
            userResponseDtoMapper.toUserResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK)))
        .thenReturn(responseExpected);

    final UserResponseDto response = userControllerImpl.createUser(createUserDto);

    AssertionsForClassTypes.assertThat(response)
        .usingRecursiveComparison()
        .isEqualTo(responseExpected);

    Mockito.verify(createUserCommandDtoMapper).toCreateUserCommand(createUserDto);
    Mockito.verify(createUserUseCase).execute(Mockito.any(CreateUserCommand.class));
    Mockito.verify(userResponseDtoMapper)
        .toUserResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK));
    Mockito.verify(clock).instant();
  }

  @Test
  void createUserShouldPropagateIllegalArgumentExceptionWhenEmailIsInvalid() {
    final UserCreateDto createUserDto =
        UserCreateDtoTestDataBuilder.builder().build().userCreateDto();
    final String errorMessage = "Invalid email";

    Mockito.when(createUserUseCase.execute(Mockito.any(CreateUserCommand.class)))
        .thenThrow(new IllegalArgumentException(errorMessage));

    AssertionsForClassTypes.assertThatThrownBy(() -> userControllerImpl.createUser(createUserDto))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage(errorMessage);

    Mockito.verify(createUserCommandDtoMapper).toCreateUserCommand(createUserDto);
    Mockito.verify(createUserUseCase).execute(Mockito.any(CreateUserCommand.class));
  }

  @Test
  void createUserShouldPropagateDomainExceptionWhenDomainExceptionOccurs() {
    final UserCreateDto createUserDto =
        UserCreateDtoTestDataBuilder.builder().build().userCreateDto();
    final String errorMessage = "domain exception";

    Mockito.when(createUserUseCase.execute(Mockito.any(CreateUserCommand.class)))
        .thenThrow(new DomainException(errorMessage, FailureType.NON_RETRYABLE));

    AssertionsForClassTypes.assertThatThrownBy(() -> userControllerImpl.createUser(createUserDto))
        .isInstanceOf(DomainException.class)
        .hasMessage(errorMessage);

    Mockito.verify(createUserCommandDtoMapper).toCreateUserCommand(createUserDto);
    Mockito.verify(createUserUseCase).execute(Mockito.any(CreateUserCommand.class));
  }

  @Test
  void createUserShouldPropagateRuntimeExceptionWhenUnexpectedExceptionOccurs() {
    final UserCreateDto createUserDto =
        UserCreateDtoTestDataBuilder.builder().build().userCreateDto();
    final String errorMessage = "Unexpected error";

    Mockito.when(createUserUseCase.execute(Mockito.any(CreateUserCommand.class)))
        .thenThrow(new RuntimeException(errorMessage));

    AssertionsForClassTypes.assertThatThrownBy(() -> userControllerImpl.createUser(createUserDto))
        .isInstanceOf(RuntimeException.class)
        .hasMessage(errorMessage);

    Mockito.verify(createUserCommandDtoMapper).toCreateUserCommand(createUserDto);
    Mockito.verify(createUserUseCase).execute(Mockito.any(CreateUserCommand.class));
  }

  @Test
  void getUserByUuidShouldReturnOkWhenUserExists() {
    final User user = UserTestDataBuilder.builder().build().user();

    Mockito.when(findUserByUserIdUseCase.query(Mockito.any(FindUserByUserIdQuery.class)))
        .thenReturn(user);

    final UserResponseDto responseExpected =
        UserResponseDtoTestDataBuilder.builder().build().userResponseDto();
    Mockito.when(
            userResponseDtoMapper.toUserResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK)))
        .thenReturn(responseExpected);

    final UserResponseDto response = userControllerImpl.getUserByUuid(user.getId());

    AssertionsForClassTypes.assertThat(response)
        .usingRecursiveComparison()
        .isEqualTo(responseExpected);

    Mockito.verify(findUserByUserIdQueryDtoMapper).toFindUserByUserIdQuery(user.getId());
    Mockito.verify(findUserByUserIdUseCase).query(Mockito.any(FindUserByUserIdQuery.class));
    Mockito.verify(userResponseDtoMapper)
        .toUserResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK));
    Mockito.verify(clock).instant();
  }

  @Test
  void getUserByUuidShouldPropagateDomainExceptionWhenDomainExceptionOccurs() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = "domain exception";

    Mockito.when(findUserByUserIdUseCase.query(Mockito.any(FindUserByUserIdQuery.class)))
        .thenThrow(new DomainException(errorMessage, FailureType.NON_RETRYABLE));

    AssertionsForClassTypes.assertThatThrownBy(() -> userControllerImpl.getUserByUuid(user.getId()))
        .isInstanceOf(DomainException.class)
        .hasMessage(errorMessage);

    Mockito.verify(findUserByUserIdQueryDtoMapper).toFindUserByUserIdQuery(user.getId());
    Mockito.verify(findUserByUserIdUseCase).query(Mockito.any(FindUserByUserIdQuery.class));
  }

  @Test
  void getUserByUuidShouldPropagateResourceNotFoundExceptionWhenUserNotFound() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = HttpStatus.NOT_FOUND.getReasonPhrase();

    Mockito.when(findUserByUserIdUseCase.query(Mockito.any(FindUserByUserIdQuery.class)))
        .thenThrow(new ResourceNotFoundException(errorMessage, FailureType.NON_RETRYABLE));

    AssertionsForClassTypes.assertThatThrownBy(() -> userControllerImpl.getUserByUuid(user.getId()))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage(errorMessage);

    Mockito.verify(findUserByUserIdQueryDtoMapper).toFindUserByUserIdQuery(user.getId());
    Mockito.verify(findUserByUserIdUseCase).query(Mockito.any(FindUserByUserIdQuery.class));
  }

  @Test
  void getUserByUuidShouldPropagateRuntimeExceptionWhenUnexpectedExceptionOccurs() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = "Unexpected error";

    Mockito.when(findUserByUserIdUseCase.query(Mockito.any(FindUserByUserIdQuery.class)))
        .thenThrow(new RuntimeException(errorMessage));

    AssertionsForClassTypes.assertThatThrownBy(() -> userControllerImpl.getUserByUuid(user.getId()))
        .isInstanceOf(RuntimeException.class)
        .hasMessage(errorMessage);

    Mockito.verify(findUserByUserIdQueryDtoMapper).toFindUserByUserIdQuery(user.getId());
    Mockito.verify(findUserByUserIdUseCase).query(Mockito.any(FindUserByUserIdQuery.class));
  }

  @Test
  void deleteUserByUuidShouldReturnOkWhenUserExists() {
    final User user = UserTestDataBuilder.builder().build().user();

    Mockito.when(deleteUserUseCase.execute(Mockito.any(DeleteUserCommand.class))).thenReturn(user);

    final UserResponseDto responseExpected =
        UserResponseDtoTestDataBuilder.builder().build().userResponseDto();
    Mockito.when(
            userResponseDtoMapper.toUserResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK)))
        .thenReturn(responseExpected);

    final UserResponseDto response = userControllerImpl.deleteUserByUuid(user.getId());

    AssertionsForClassTypes.assertThat(response)
        .usingRecursiveComparison()
        .isEqualTo(responseExpected);

    Mockito.verify(deleteUserCommandDtoMapper).toDeleteUserCommand(user.getId());
    Mockito.verify(deleteUserUseCase).execute(Mockito.any(DeleteUserCommand.class));
    Mockito.verify(userResponseDtoMapper)
        .toUserResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK));
    Mockito.verify(clock).instant();
  }

  @Test
  void deleteUserByUuidShouldPropagateDomainExceptionWhenDomainExceptionOccurs() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = "domain exception";

    Mockito.when(deleteUserUseCase.execute(Mockito.any(DeleteUserCommand.class)))
        .thenThrow(new DomainException(errorMessage, FailureType.NON_RETRYABLE));

    AssertionsForClassTypes.assertThatThrownBy(
            () -> userControllerImpl.deleteUserByUuid(user.getId()))
        .isInstanceOf(DomainException.class)
        .hasMessage(errorMessage);

    Mockito.verify(deleteUserCommandDtoMapper).toDeleteUserCommand(user.getId());
    Mockito.verify(deleteUserUseCase).execute(Mockito.any(DeleteUserCommand.class));
  }

  @Test
  void deleteUserByUuidShouldPropagateRuntimeExceptionWhenUnexpectedExceptionOccurs() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = "Unexpected error";

    Mockito.when(deleteUserUseCase.execute(Mockito.any(DeleteUserCommand.class)))
        .thenThrow(new RuntimeException(errorMessage));

    AssertionsForClassTypes.assertThatThrownBy(
            () -> userControllerImpl.deleteUserByUuid(user.getId()))
        .isInstanceOf(RuntimeException.class)
        .hasMessage(errorMessage);

    Mockito.verify(deleteUserCommandDtoMapper).toDeleteUserCommand(user.getId());
    Mockito.verify(deleteUserUseCase).execute(Mockito.any(DeleteUserCommand.class));
  }

  @Test
  void updateUserByUuidShouldReturnOkWhenRequestIsValid() {
    final User user = UserTestDataBuilder.builder().build().user();

    Mockito.when(updateUserUseCase.execute(Mockito.any(UpdateUserCommand.class))).thenReturn(user);

    final UserResponseDto responseExpected =
        UserResponseDtoTestDataBuilder.builder().build().userResponseDto();
    Mockito.when(
            userResponseDtoMapper.toUserResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK)))
        .thenReturn(responseExpected);

    final UserResponseDto response =
        userControllerImpl.updateUserByUuid(
            user.getId(), UserUpdateDtoTestDataBuilder.builder().build().userUpdateDto());

    AssertionsForClassTypes.assertThat(response)
        .usingRecursiveComparison()
        .isEqualTo(responseExpected);

    Mockito.verify(updateUserCommandDtoMapper)
        .toUpdateUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(updateUserUseCase).execute(Mockito.any(UpdateUserCommand.class));
    Mockito.verify(userResponseDtoMapper)
        .toUserResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK));
    Mockito.verify(clock).instant();
  }

  @Test
  void updateUserByUuidShouldPropagateIllegalArgumentExceptionWhenInvalidInput() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = "Invalid update";

    Mockito.when(updateUserUseCase.execute(Mockito.any(UpdateUserCommand.class)))
        .thenThrow(new IllegalArgumentException(errorMessage));

    AssertionsForClassTypes.assertThatThrownBy(
            () ->
                userControllerImpl.updateUserByUuid(
                    user.getId(), UserUpdateDtoTestDataBuilder.builder().build().userUpdateDto()))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage(errorMessage);

    Mockito.verify(updateUserCommandDtoMapper)
        .toUpdateUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(updateUserUseCase).execute(Mockito.any(UpdateUserCommand.class));
  }

  @Test
  void updateUserByUuidShouldPropagateDomainExceptionWhenDomainExceptionOccurs() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = "domain exception";

    Mockito.when(updateUserUseCase.execute(Mockito.any(UpdateUserCommand.class)))
        .thenThrow(new DomainException(errorMessage, FailureType.NON_RETRYABLE));

    AssertionsForClassTypes.assertThatThrownBy(
            () ->
                userControllerImpl.updateUserByUuid(
                    user.getId(), UserUpdateDtoTestDataBuilder.builder().build().userUpdateDto()))
        .isInstanceOf(DomainException.class)
        .hasMessage(errorMessage);

    Mockito.verify(updateUserCommandDtoMapper)
        .toUpdateUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(updateUserUseCase).execute(Mockito.any(UpdateUserCommand.class));
  }

  @Test
  void updateUserByUuidShouldPropagateRuntimeExceptionWhenUnexpectedExceptionOccurs() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = "Unexpected error";

    Mockito.when(updateUserUseCase.execute(Mockito.any(UpdateUserCommand.class)))
        .thenThrow(new RuntimeException(errorMessage));

    AssertionsForClassTypes.assertThatThrownBy(
            () ->
                userControllerImpl.updateUserByUuid(
                    user.getId(), UserUpdateDtoTestDataBuilder.builder().build().userUpdateDto()))
        .isInstanceOf(RuntimeException.class)
        .hasMessage(errorMessage);

    Mockito.verify(updateUserCommandDtoMapper)
        .toUpdateUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(updateUserUseCase).execute(Mockito.any(UpdateUserCommand.class));
  }

  @Test
  void updateUserByUuidShouldPropagateResourceNotFoundExceptionWhenUserNotFound() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = HttpStatus.NOT_FOUND.getReasonPhrase();

    Mockito.when(updateUserUseCase.execute(Mockito.any(UpdateUserCommand.class)))
        .thenThrow(new ResourceNotFoundException(errorMessage, FailureType.NON_RETRYABLE));

    AssertionsForClassTypes.assertThatThrownBy(
            () ->
                userControllerImpl.updateUserByUuid(
                    user.getId(), UserUpdateDtoTestDataBuilder.builder().build().userUpdateDto()))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage(errorMessage);

    Mockito.verify(updateUserCommandDtoMapper)
        .toUpdateUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(updateUserUseCase).execute(Mockito.any(UpdateUserCommand.class));
  }

  @Test
  void patchUserByUuidShouldReturnOkWhenRequestIsValid() {
    final User user = UserTestDataBuilder.builder().build().user();

    Mockito.when(patchUserUseCase.execute(Mockito.any(PatchUserCommand.class))).thenReturn(user);

    final UserResponseDto responseExpected =
        UserResponseDtoTestDataBuilder.builder()
            .userReadDto(UserReadDtoTestDataBuilder.builder().build().userReadDto())
            .build()
            .userResponseDto();
    Mockito.when(
            userResponseDtoMapper.toUserResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK)))
        .thenReturn(responseExpected);

    final UserResponseDto response =
        userControllerImpl.patchUserByUuid(
            user.getId(), UserPatchDtoTestDataBuilder.builder().build().userPatchDto());

    AssertionsForClassTypes.assertThat(response)
        .usingRecursiveComparison()
        .isEqualTo(responseExpected);

    Mockito.verify(patchUserCommandDtoMapper)
        .toPatchUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(patchUserUseCase).execute(Mockito.any(PatchUserCommand.class));
    Mockito.verify(userResponseDtoMapper)
        .toUserResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK));
    Mockito.verify(clock).instant();
  }

  @Test
  void patchUserByUuidShouldPropagateResourceNotFoundExceptionWhenUserNotFound() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = HttpStatus.NOT_FOUND.getReasonPhrase();

    Mockito.when(patchUserUseCase.execute(Mockito.any(PatchUserCommand.class)))
        .thenThrow(new ResourceNotFoundException(errorMessage, FailureType.NON_RETRYABLE));

    AssertionsForClassTypes.assertThatThrownBy(
            () ->
                userControllerImpl.patchUserByUuid(
                    user.getId(), UserPatchDtoTestDataBuilder.builder().build().userPatchDto()))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage(errorMessage);

    Mockito.verify(patchUserCommandDtoMapper)
        .toPatchUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(patchUserUseCase).execute(Mockito.any(PatchUserCommand.class));
  }

  @Test
  void patchUserByUuidShouldPropagateIllegalArgumentExceptionWhenInvalidInput() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = "Invalid patch";

    Mockito.when(patchUserUseCase.execute(Mockito.any(PatchUserCommand.class)))
        .thenThrow(new IllegalArgumentException(errorMessage));

    AssertionsForClassTypes.assertThatThrownBy(
            () ->
                userControllerImpl.patchUserByUuid(
                    user.getId(), UserPatchDtoTestDataBuilder.builder().build().userPatchDto()))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage(errorMessage);

    Mockito.verify(patchUserCommandDtoMapper)
        .toPatchUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(patchUserUseCase).execute(Mockito.any(PatchUserCommand.class));
  }

  @Test
  void patchUserByUuidShouldPropagateDomainExceptionWhenDomainExceptionOccurs() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = "domain exception";

    Mockito.when(patchUserUseCase.execute(Mockito.any(PatchUserCommand.class)))
        .thenThrow(new DomainException(errorMessage, FailureType.NON_RETRYABLE));

    AssertionsForClassTypes.assertThatThrownBy(
            () ->
                userControllerImpl.patchUserByUuid(
                    user.getId(), UserPatchDtoTestDataBuilder.builder().build().userPatchDto()))
        .isInstanceOf(DomainException.class)
        .hasMessage(errorMessage);

    Mockito.verify(patchUserCommandDtoMapper)
        .toPatchUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(patchUserUseCase).execute(Mockito.any(PatchUserCommand.class));
  }

  @Test
  void patchUserByUuidShouldPropagateRuntimeExceptionWhenUnexpectedExceptionOccurs() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = "Unexpected error";

    Mockito.when(patchUserUseCase.execute(Mockito.any(PatchUserCommand.class)))
        .thenThrow(new RuntimeException(errorMessage));

    AssertionsForClassTypes.assertThatThrownBy(
            () ->
                userControllerImpl.patchUserByUuid(
                    user.getId(), UserPatchDtoTestDataBuilder.builder().build().userPatchDto()))
        .isInstanceOf(RuntimeException.class)
        .hasMessage(errorMessage);

    Mockito.verify(patchUserCommandDtoMapper)
        .toPatchUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(patchUserUseCase).execute(Mockito.any(PatchUserCommand.class));
  }

  @Test
  void headUserByUuidShouldReturnOkWhenUserExists() {
    final User user = UserTestDataBuilder.builder().build().user();

    AssertionsForClassTypes.assertThatCode(() -> userControllerImpl.headUserByUuid(user.getId()))
        .doesNotThrowAnyException();

    Mockito.verify(userExistsQueryDtoMapper).toUserExistsQuery(user.getId());
    Mockito.verify(userExistsUseCase).query(Mockito.any(UserExistsQuery.class));
  }

  @Test
  void headUserByUuidShouldPropagateResourceNotFoundExceptionWhenUserNotFound() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = HttpStatus.NOT_FOUND.getReasonPhrase();

    Mockito.when(userExistsUseCase.query(Mockito.any(UserExistsQuery.class)))
        .thenThrow(new ResourceNotFoundException(errorMessage, FailureType.NON_RETRYABLE));

    AssertionsForClassTypes.assertThatThrownBy(
            () -> userControllerImpl.headUserByUuid(user.getId()))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage(errorMessage);

    Mockito.verify(userExistsQueryDtoMapper).toUserExistsQuery(user.getId());
    Mockito.verify(userExistsUseCase).query(Mockito.any(UserExistsQuery.class));
  }

  @Test
  void headUserByUuidShouldPropagateDomainExceptionWhenDomainExceptionOccurs() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = "domain exception";

    Mockito.when(userExistsUseCase.query(Mockito.any(UserExistsQuery.class)))
        .thenThrow(new DomainException(errorMessage, FailureType.NON_RETRYABLE));

    AssertionsForClassTypes.assertThatThrownBy(
            () -> userControllerImpl.headUserByUuid(user.getId()))
        .isInstanceOf(DomainException.class)
        .hasMessage(errorMessage);

    Mockito.verify(userExistsQueryDtoMapper).toUserExistsQuery(user.getId());
    Mockito.verify(userExistsUseCase).query(Mockito.any(UserExistsQuery.class));
  }

  @Test
  void headUserByUuidShouldPropagateRuntimeExceptionWhenUnexpectedExceptionOccurs() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = "Unexpected error";

    Mockito.when(userExistsUseCase.query(Mockito.any(UserExistsQuery.class)))
        .thenThrow(new RuntimeException(errorMessage));

    AssertionsForClassTypes.assertThatThrownBy(
            () -> userControllerImpl.headUserByUuid(user.getId()))
        .isInstanceOf(RuntimeException.class)
        .hasMessage(errorMessage);

    Mockito.verify(userExistsQueryDtoMapper).toUserExistsQuery(user.getId());
    Mockito.verify(userExistsUseCase).query(Mockito.any(UserExistsQuery.class));
  }

  @Test
  void getAllUsersShouldReturnOkWithCustomPagination() {
    final User user = UserTestDataBuilder.builder().build().user();
    final Integer page = 1;
    final Integer size = 10;
    final int totalPages = 5;
    final long totalElements = 50L;

    Mockito.when(getAllUsersUseCase.query(Mockito.any(GetUsersFilteredQuery.class)))
        .thenReturn(
            PaginationResultVo.<User>builder()
                .data(Collections.singletonList(user))
                .page(page)
                .size(size)
                .totalElements(totalElements)
                .totalPages(totalPages)
                .build());

    final UsersResponseDto expectedBody =
        UsersResponseDtoTestDataBuilder.builder().build().usersResponseDto();
    expectedBody.setPagination(
        new ResponsePaginationDto()
            .page(page)
            .size(size)
            .totalElements(totalElements)
            .totalPages(totalPages));
    final UsersResponseDto responseExpected = expectedBody;
    Mockito.when(
            usersResponseDtoMapper.toUsersResponseDto(
                Mockito.any(), Mockito.any(OffsetDateTime.class)))
        .thenReturn(responseExpected);

    final UsersResponseDto response = userControllerImpl.getAllUsers(null, null, page, size);

    AssertionsForClassTypes.assertThat(response)
        .usingRecursiveComparison()
        .isEqualTo(responseExpected);

    Mockito.verify(getAllUserQueryDtoMapper)
        .toGetAllUserQuery(
            null,
            null,
            PaginationVoTestDataBuilder.builder().page(page).size(size).build().paginationVo());
    Mockito.verify(getAllUsersUseCase).query(Mockito.any(GetUsersFilteredQuery.class));
    Mockito.verify(usersResponseDtoMapper)
        .toUsersResponseDto(
            Mockito.<PaginationResultVo<User>>any(),
            Mockito.eq(OffsetDateTime.now(TestTime.FIXED_CLOCK)));
    Mockito.verify(clock).instant();
  }

  @Test
  void getAllUsersShouldPropagateInvalidValueExceptionWhenDomainExceptionOccurs() {
    final String errorMessage = ExceptionMessage.EMAIL_NO_ALLOWED_MESSAGE + "blocked@banned.com";

    Mockito.when(getAllUsersUseCase.query(Mockito.any(GetUsersFilteredQuery.class)))
        .thenThrow(new InvalidValueException(errorMessage, FailureType.NON_RETRYABLE));

    AssertionsForClassTypes.assertThatThrownBy(
            () -> userControllerImpl.getAllUsers(null, null, 0, 100))
        .isInstanceOf(InvalidValueException.class)
        .hasMessage(errorMessage);

    Mockito.verify(getAllUsersUseCase).query(Mockito.any(GetUsersFilteredQuery.class));
  }

  @Test
  void getAllUsersShouldPropagateRuntimeExceptionWhenUnexpectedExceptionOccurs() {
    final String errorMessage = "Unexpected error";

    Mockito.when(getAllUsersUseCase.query(Mockito.any(GetUsersFilteredQuery.class)))
        .thenThrow(new RuntimeException(errorMessage));

    AssertionsForClassTypes.assertThatThrownBy(
            () -> userControllerImpl.getAllUsers(null, null, 0, 100))
        .isInstanceOf(RuntimeException.class)
        .hasMessage(errorMessage);

    Mockito.verify(getAllUsersUseCase).query(Mockito.any(GetUsersFilteredQuery.class));
  }
}
