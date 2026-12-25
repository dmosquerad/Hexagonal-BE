package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.adapter.user.impl;

import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentSynchronousCommand;
import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.application.model.command.user.DeleteUserCommand;
import com.architecture.hexagonal.application.model.command.user.PatchUserCommand;
import com.architecture.hexagonal.application.model.command.user.UpdateUserCommand;
import com.architecture.hexagonal.application.model.query.user.FindUserByUserIdQuery;
import com.architecture.hexagonal.application.model.query.user.GetUsersFilteredQuery;
import com.architecture.hexagonal.application.model.query.user.UserExistsQuery;
import com.architecture.hexagonal.application.service.idempotency.impl.IdempotencySynchronousServiceImpl;
import com.architecture.hexagonal.application.usecase.idempotency.process.impl.ProcessIdempotentSynchronousUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.create.impl.CreateUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.delete.impl.DeleteUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.patch.impl.PatchUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.update.impl.UpdateUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.query.exists.impl.UserExistsUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.query.findbyid.impl.FindUserByUserIdUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.query.getall.impl.GetAllUsersUseCaseImpl;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.ResponsePaginationDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserCreateDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserPatchDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserResponseDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UsersResponseDto;
import com.architecture.hexagonal.domain.databuilder.model.entity.user.UserTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyRequestTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.pagination.PaginationVoTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.time.TestTime;
import com.architecture.hexagonal.domain.exception.DomainException;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.exception.InvalidValueException;
import com.architecture.hexagonal.domain.exception.ResourceNotFoundException;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.model.vo.exception.FailureType;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationResultVo;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto.UserCreateDtoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto.UserPatchDtoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto.UserReadDtoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto.UserResponseDtoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto.UserUpdateDtoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto.UsersResponseDtoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.user.*;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class UserControllerAdapterImplTest {

  @Mock private CreateUserUseCaseImpl createUserUseCaseImpl;

  @Mock
  private ProcessIdempotentSynchronousUseCaseImpl<UserCreateDto, UserResponseDto>
      createUserIdempotentUseCase;

  @Mock
  private ProcessIdempotentSynchronousUseCaseImpl<UserPatchDto, UserResponseDto>
      patchUserIdempotentUseCase;

  @Mock private DeleteUserUseCaseImpl deleteUserUseCaseImpl;
  @Mock private UpdateUserUseCaseImpl updateUserUseCaseImpl;
  @Mock private PatchUserUseCaseImpl patchUserUseCaseImpl;
  @Mock private FindUserByUserIdUseCaseImpl findUserByUserIdUseCaseImpl;
  @Mock private UserExistsUseCaseImpl userExistsUseCaseImpl;
  @Mock private GetAllUsersUseCaseImpl getAllUsersUseCaseImpl;
  @Mock private HttpServletRequest httpServletRequest;

  @Mock private UserResponseDtoMapper userResponseDtoMapper;

  @Spy private Clock clock = TestTime.FIXED_CLOCK;

  @Spy
  private UserRequestDtoMapper userRequestDtoMapper = Mappers.getMapper(UserRequestDtoMapper.class);

  private UserControllerAdapterImpl userControllerAdapterImpl;

  @BeforeEach
  void setUp() {
    userControllerAdapterImpl =
        new UserControllerAdapterImpl(
            createUserUseCaseImpl,
            createUserIdempotentUseCase,
            patchUserIdempotentUseCase,
            deleteUserUseCaseImpl,
            updateUserUseCaseImpl,
            patchUserUseCaseImpl,
            findUserByUserIdUseCaseImpl,
            userExistsUseCaseImpl,
            getAllUsersUseCaseImpl,
            userRequestDtoMapper,
            userResponseDtoMapper,
            httpServletRequest,
            clock);
  }

  @Test
  void springShouldInjectTheSameGenericUseCaseForBothRequestTypes() {
    try (final AnnotationConfigApplicationContext context =
        new AnnotationConfigApplicationContext()) {
      context.registerBean(
          IdempotencySynchronousServiceImpl.class,
          () -> Mockito.mock(IdempotencySynchronousServiceImpl.class));
      context.registerBean(ProcessIdempotentSynchronousUseCaseImpl.class);
      context.registerBean(TypedUseCaseDependencies.class);
      context.refresh();

      final TypedUseCaseDependencies dependencies = context.getBean(TypedUseCaseDependencies.class);
      AssertionsForClassTypes.assertThat(dependencies.create()).isSameAs(dependencies.patch());
    }
  }

  record TypedUseCaseDependencies(
      ProcessIdempotentSynchronousUseCaseImpl<UserCreateDto, UserResponseDto> create,
      ProcessIdempotentSynchronousUseCaseImpl<UserPatchDto, UserResponseDto> patch) {
    @Autowired
    TypedUseCaseDependencies {}
  }

  @Test
  void getAllUsersShouldReturnOkWhenUsersExist() {
    final User user = UserTestDataBuilder.builder().build().user();

    final String host = "";
    final Boolean blockEmail = false;
    final Integer page = 0;
    final Integer size = 100;
    final int totalPages = 1;
    final long totalElements = 1L;

    Mockito.when(getAllUsersUseCaseImpl.query(Mockito.any(GetUsersFilteredQuery.class)))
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
            userResponseDtoMapper.toUsersResponseDto(
                Mockito.any(), Mockito.any(OffsetDateTime.class)))
        .thenReturn(responseExpected);

    final UsersResponseDto response =
        userControllerAdapterImpl.getAllUsers(host, blockEmail, page, size);

    AssertionsForClassTypes.assertThat(response)
        .usingRecursiveComparison()
        .isEqualTo(responseExpected);

    Mockito.verify(userRequestDtoMapper)
        .toGetAllUserQuery(
            host,
            blockEmail,
            PaginationVoTestDataBuilder.builder().page(page).size(size).build().paginationVo());
    Mockito.verify(getAllUsersUseCaseImpl).query(Mockito.any(GetUsersFilteredQuery.class));
    Mockito.verify(userResponseDtoMapper)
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

    Mockito.when(createUserUseCaseImpl.execute(Mockito.any(CreateUserCommand.class)))
        .thenReturn(user);

    final UserResponseDto responseExpected =
        UserResponseDtoTestDataBuilder.builder().build().userResponseDto();
    Mockito.when(
            userResponseDtoMapper.toUserResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK)))
        .thenReturn(responseExpected);

    final UserResponseDto response = userControllerAdapterImpl.createUser(createUserDto, null);

    AssertionsForClassTypes.assertThat(response)
        .usingRecursiveComparison()
        .isEqualTo(responseExpected);

    Mockito.verify(userRequestDtoMapper).toCreateUserCommand(createUserDto);
    Mockito.verify(createUserUseCaseImpl).execute(Mockito.any(CreateUserCommand.class));
    Mockito.verify(userResponseDtoMapper)
        .toUserResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK));
    Mockito.verify(clock).instant();
  }

  @Test
  void createUserShouldFingerprintAndCaptureTheRequest() {
    final UUID idempotencyKey = UUID.fromString("00000000-0000-0000-0000-000000000051");
    final UserResponseDto response = new UserResponseDto();
    final UserCreateDto firstRequest =
        UserCreateDtoTestDataBuilder.builder().build().userCreateDto();
    final UserCreateDto secondRequest =
        UserCreateDtoTestDataBuilder.builder().name("Different User").build().userCreateDto();
    Mockito.when(httpServletRequest.getMethod()).thenReturn("POST");
    Mockito.when(httpServletRequest.getRequestURI()).thenReturn("/users");
    Mockito.when(createUserIdempotentUseCase.execute(Mockito.any()))
        .thenReturn(Optional.of(response));

    userControllerAdapterImpl.createUser(firstRequest, idempotencyKey);
    userControllerAdapterImpl.createUser(secondRequest, idempotencyKey);

    final ArgumentCaptor<ExecuteIdempotentSynchronousCommand> commandCaptor =
        ArgumentCaptor.forClass(ExecuteIdempotentSynchronousCommand.class);
    Mockito.verify(createUserIdempotentUseCase, Mockito.times(2)).execute(commandCaptor.capture());
    final IdempotencyRequest<?> firstSnapshot =
        commandCaptor.getAllValues().get(0).requestSnapshot();
    final IdempotencyRequest<?> secondSnapshot =
        commandCaptor.getAllValues().get(1).requestSnapshot();
    final IdempotencyRequest<?> expectedFirstSnapshot =
        IdempotencyRequestTestDataBuilder.<UserCreateDto>builder()
            .idempotencyId(idempotencyKey)
            .method("POST")
            .path("/users")
            .body(firstRequest)
            .build()
            .idempotencyRequest();
    final IdempotencyRequest<?> expectedSecondSnapshot =
        IdempotencyRequestTestDataBuilder.<UserCreateDto>builder()
            .idempotencyId(idempotencyKey)
            .method("POST")
            .path("/users")
            .body(secondRequest)
            .build()
            .idempotencyRequest();

    AssertionsForClassTypes.assertThat(firstSnapshot).isEqualTo(expectedFirstSnapshot);
    AssertionsForClassTypes.assertThat(firstSnapshot.body()).isSameAs(firstRequest);
    AssertionsForClassTypes.assertThat(secondSnapshot).isEqualTo(expectedSecondSnapshot);
    AssertionsForClassTypes.assertThat(secondSnapshot.body()).isSameAs(secondRequest);
  }

  @Test
  void createUserShouldPropagateIllegalArgumentExceptionWhenEmailIsInvalid() {
    final UserCreateDto createUserDto =
        UserCreateDtoTestDataBuilder.builder().build().userCreateDto();
    final String errorMessage = "Invalid email";

    Mockito.when(createUserUseCaseImpl.execute(Mockito.any(CreateUserCommand.class)))
        .thenThrow(new IllegalArgumentException(errorMessage));

    AssertionsForClassTypes.assertThatThrownBy(
            () -> userControllerAdapterImpl.createUser(createUserDto))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage(errorMessage);

    Mockito.verify(userRequestDtoMapper).toCreateUserCommand(createUserDto);
    Mockito.verify(createUserUseCaseImpl).execute(Mockito.any(CreateUserCommand.class));
  }

  @Test
  void createUserShouldPropagateDomainExceptionWhenDomainExceptionOccurs() {
    final UserCreateDto createUserDto =
        UserCreateDtoTestDataBuilder.builder().build().userCreateDto();
    final String errorMessage = "domain exception";

    Mockito.when(createUserUseCaseImpl.execute(Mockito.any(CreateUserCommand.class)))
        .thenThrow(new DomainException(errorMessage, FailureType.NON_RETRYABLE));

    AssertionsForClassTypes.assertThatThrownBy(
            () -> userControllerAdapterImpl.createUser(createUserDto))
        .isInstanceOf(DomainException.class)
        .hasMessage(errorMessage);

    Mockito.verify(userRequestDtoMapper).toCreateUserCommand(createUserDto);
    Mockito.verify(createUserUseCaseImpl).execute(Mockito.any(CreateUserCommand.class));
  }

  @Test
  void createUserShouldPropagateRuntimeExceptionWhenUnexpectedExceptionOccurs() {
    final UserCreateDto createUserDto =
        UserCreateDtoTestDataBuilder.builder().build().userCreateDto();
    final String errorMessage = "Unexpected error";

    Mockito.when(createUserUseCaseImpl.execute(Mockito.any(CreateUserCommand.class)))
        .thenThrow(new RuntimeException(errorMessage));

    AssertionsForClassTypes.assertThatThrownBy(
            () -> userControllerAdapterImpl.createUser(createUserDto))
        .isInstanceOf(RuntimeException.class)
        .hasMessage(errorMessage);

    Mockito.verify(userRequestDtoMapper).toCreateUserCommand(createUserDto);
    Mockito.verify(createUserUseCaseImpl).execute(Mockito.any(CreateUserCommand.class));
  }

  @Test
  void getUserByUuidShouldReturnOkWhenUserExists() {
    final User user = UserTestDataBuilder.builder().build().user();

    Mockito.when(findUserByUserIdUseCaseImpl.query(Mockito.any(FindUserByUserIdQuery.class)))
        .thenReturn(user);

    final UserResponseDto responseExpected =
        UserResponseDtoTestDataBuilder.builder().build().userResponseDto();
    Mockito.when(
            userResponseDtoMapper.toUserResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK)))
        .thenReturn(responseExpected);

    final UserResponseDto response = userControllerAdapterImpl.getUserByUuid(user.getId());

    AssertionsForClassTypes.assertThat(response)
        .usingRecursiveComparison()
        .isEqualTo(responseExpected);

    Mockito.verify(userRequestDtoMapper).toFindUserByUserIdQuery(user.getId());
    Mockito.verify(findUserByUserIdUseCaseImpl).query(Mockito.any(FindUserByUserIdQuery.class));
    Mockito.verify(userResponseDtoMapper)
        .toUserResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK));
    Mockito.verify(clock).instant();
  }

  @Test
  void getUserByUuidShouldPropagateDomainExceptionWhenDomainExceptionOccurs() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = "domain exception";

    Mockito.when(findUserByUserIdUseCaseImpl.query(Mockito.any(FindUserByUserIdQuery.class)))
        .thenThrow(new DomainException(errorMessage, FailureType.NON_RETRYABLE));

    AssertionsForClassTypes.assertThatThrownBy(
            () -> userControllerAdapterImpl.getUserByUuid(user.getId()))
        .isInstanceOf(DomainException.class)
        .hasMessage(errorMessage);

    Mockito.verify(userRequestDtoMapper).toFindUserByUserIdQuery(user.getId());
    Mockito.verify(findUserByUserIdUseCaseImpl).query(Mockito.any(FindUserByUserIdQuery.class));
  }

  @Test
  void getUserByUuidShouldPropagateResourceNotFoundExceptionWhenUserNotFound() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = HttpStatus.NOT_FOUND.getReasonPhrase();

    Mockito.when(findUserByUserIdUseCaseImpl.query(Mockito.any(FindUserByUserIdQuery.class)))
        .thenThrow(new ResourceNotFoundException(errorMessage, FailureType.NON_RETRYABLE));

    AssertionsForClassTypes.assertThatThrownBy(
            () -> userControllerAdapterImpl.getUserByUuid(user.getId()))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage(errorMessage);

    Mockito.verify(userRequestDtoMapper).toFindUserByUserIdQuery(user.getId());
    Mockito.verify(findUserByUserIdUseCaseImpl).query(Mockito.any(FindUserByUserIdQuery.class));
  }

  @Test
  void getUserByUuidShouldPropagateRuntimeExceptionWhenUnexpectedExceptionOccurs() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = "Unexpected error";

    Mockito.when(findUserByUserIdUseCaseImpl.query(Mockito.any(FindUserByUserIdQuery.class)))
        .thenThrow(new RuntimeException(errorMessage));

    AssertionsForClassTypes.assertThatThrownBy(
            () -> userControllerAdapterImpl.getUserByUuid(user.getId()))
        .isInstanceOf(RuntimeException.class)
        .hasMessage(errorMessage);

    Mockito.verify(userRequestDtoMapper).toFindUserByUserIdQuery(user.getId());
    Mockito.verify(findUserByUserIdUseCaseImpl).query(Mockito.any(FindUserByUserIdQuery.class));
  }

  @Test
  void deleteUserByUuidShouldReturnOkWhenUserExists() {
    final User user = UserTestDataBuilder.builder().build().user();

    Mockito.when(deleteUserUseCaseImpl.execute(Mockito.any(DeleteUserCommand.class)))
        .thenReturn(user);

    final UserResponseDto responseExpected =
        UserResponseDtoTestDataBuilder.builder().build().userResponseDto();
    Mockito.when(
            userResponseDtoMapper.toUserResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK)))
        .thenReturn(responseExpected);

    final UserResponseDto response = userControllerAdapterImpl.deleteUserByUuid(user.getId());

    AssertionsForClassTypes.assertThat(response)
        .usingRecursiveComparison()
        .isEqualTo(responseExpected);

    Mockito.verify(userRequestDtoMapper).toDeleteUserCommand(user.getId());
    Mockito.verify(deleteUserUseCaseImpl).execute(Mockito.any(DeleteUserCommand.class));
    Mockito.verify(userResponseDtoMapper)
        .toUserResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK));
    Mockito.verify(clock).instant();
  }

  @Test
  void deleteUserByUuidShouldPropagateDomainExceptionWhenDomainExceptionOccurs() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = "domain exception";

    Mockito.when(deleteUserUseCaseImpl.execute(Mockito.any(DeleteUserCommand.class)))
        .thenThrow(new DomainException(errorMessage, FailureType.NON_RETRYABLE));

    AssertionsForClassTypes.assertThatThrownBy(
            () -> userControllerAdapterImpl.deleteUserByUuid(user.getId()))
        .isInstanceOf(DomainException.class)
        .hasMessage(errorMessage);

    Mockito.verify(userRequestDtoMapper).toDeleteUserCommand(user.getId());
    Mockito.verify(deleteUserUseCaseImpl).execute(Mockito.any(DeleteUserCommand.class));
  }

  @Test
  void deleteUserByUuidShouldPropagateRuntimeExceptionWhenUnexpectedExceptionOccurs() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = "Unexpected error";

    Mockito.when(deleteUserUseCaseImpl.execute(Mockito.any(DeleteUserCommand.class)))
        .thenThrow(new RuntimeException(errorMessage));

    AssertionsForClassTypes.assertThatThrownBy(
            () -> userControllerAdapterImpl.deleteUserByUuid(user.getId()))
        .isInstanceOf(RuntimeException.class)
        .hasMessage(errorMessage);

    Mockito.verify(userRequestDtoMapper).toDeleteUserCommand(user.getId());
    Mockito.verify(deleteUserUseCaseImpl).execute(Mockito.any(DeleteUserCommand.class));
  }

  @Test
  void updateUserByUuidShouldReturnOkWhenRequestIsValid() {
    final User user = UserTestDataBuilder.builder().build().user();

    Mockito.when(updateUserUseCaseImpl.execute(Mockito.any(UpdateUserCommand.class)))
        .thenReturn(user);

    final UserResponseDto responseExpected =
        UserResponseDtoTestDataBuilder.builder().build().userResponseDto();
    Mockito.when(
            userResponseDtoMapper.toUserResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK)))
        .thenReturn(responseExpected);

    final UserResponseDto response =
        userControllerAdapterImpl.updateUserByUuid(
            user.getId(), UserUpdateDtoTestDataBuilder.builder().build().userUpdateDto());

    AssertionsForClassTypes.assertThat(response)
        .usingRecursiveComparison()
        .isEqualTo(responseExpected);

    Mockito.verify(userRequestDtoMapper)
        .toUpdateUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(updateUserUseCaseImpl).execute(Mockito.any(UpdateUserCommand.class));
    Mockito.verify(userResponseDtoMapper)
        .toUserResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK));
    Mockito.verify(clock).instant();
  }

  @Test
  void updateUserByUuidShouldPropagateIllegalArgumentExceptionWhenInvalidInput() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = "Invalid update";

    Mockito.when(updateUserUseCaseImpl.execute(Mockito.any(UpdateUserCommand.class)))
        .thenThrow(new IllegalArgumentException(errorMessage));

    AssertionsForClassTypes.assertThatThrownBy(
            () ->
                userControllerAdapterImpl.updateUserByUuid(
                    user.getId(), UserUpdateDtoTestDataBuilder.builder().build().userUpdateDto()))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage(errorMessage);

    Mockito.verify(userRequestDtoMapper)
        .toUpdateUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(updateUserUseCaseImpl).execute(Mockito.any(UpdateUserCommand.class));
  }

  @Test
  void updateUserByUuidShouldPropagateDomainExceptionWhenDomainExceptionOccurs() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = "domain exception";

    Mockito.when(updateUserUseCaseImpl.execute(Mockito.any(UpdateUserCommand.class)))
        .thenThrow(new DomainException(errorMessage, FailureType.NON_RETRYABLE));

    AssertionsForClassTypes.assertThatThrownBy(
            () ->
                userControllerAdapterImpl.updateUserByUuid(
                    user.getId(), UserUpdateDtoTestDataBuilder.builder().build().userUpdateDto()))
        .isInstanceOf(DomainException.class)
        .hasMessage(errorMessage);

    Mockito.verify(userRequestDtoMapper)
        .toUpdateUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(updateUserUseCaseImpl).execute(Mockito.any(UpdateUserCommand.class));
  }

  @Test
  void updateUserByUuidShouldPropagateRuntimeExceptionWhenUnexpectedExceptionOccurs() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = "Unexpected error";

    Mockito.when(updateUserUseCaseImpl.execute(Mockito.any(UpdateUserCommand.class)))
        .thenThrow(new RuntimeException(errorMessage));

    AssertionsForClassTypes.assertThatThrownBy(
            () ->
                userControllerAdapterImpl.updateUserByUuid(
                    user.getId(), UserUpdateDtoTestDataBuilder.builder().build().userUpdateDto()))
        .isInstanceOf(RuntimeException.class)
        .hasMessage(errorMessage);

    Mockito.verify(userRequestDtoMapper)
        .toUpdateUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(updateUserUseCaseImpl).execute(Mockito.any(UpdateUserCommand.class));
  }

  @Test
  void updateUserByUuidShouldPropagateResourceNotFoundExceptionWhenUserNotFound() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = HttpStatus.NOT_FOUND.getReasonPhrase();

    Mockito.when(updateUserUseCaseImpl.execute(Mockito.any(UpdateUserCommand.class)))
        .thenThrow(new ResourceNotFoundException(errorMessage, FailureType.NON_RETRYABLE));

    AssertionsForClassTypes.assertThatThrownBy(
            () ->
                userControllerAdapterImpl.updateUserByUuid(
                    user.getId(), UserUpdateDtoTestDataBuilder.builder().build().userUpdateDto()))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage(errorMessage);

    Mockito.verify(userRequestDtoMapper)
        .toUpdateUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(updateUserUseCaseImpl).execute(Mockito.any(UpdateUserCommand.class));
  }

  @Test
  void patchUserByUuidShouldReturnOkWhenRequestIsValid() {
    final User user = UserTestDataBuilder.builder().build().user();

    Mockito.when(patchUserUseCaseImpl.execute(Mockito.any(PatchUserCommand.class)))
        .thenReturn(user);

    final UserResponseDto responseExpected =
        UserResponseDtoTestDataBuilder.builder()
            .userReadDto(UserReadDtoTestDataBuilder.builder().build().userReadDto())
            .build()
            .userResponseDto();
    Mockito.when(
            userResponseDtoMapper.toUserResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK)))
        .thenReturn(responseExpected);

    final UserResponseDto response =
        userControllerAdapterImpl.patchUserByUuid(
            user.getId(), UserPatchDtoTestDataBuilder.builder().build().userPatchDto());

    AssertionsForClassTypes.assertThat(response)
        .usingRecursiveComparison()
        .isEqualTo(responseExpected);

    Mockito.verify(userRequestDtoMapper)
        .toPatchUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(patchUserUseCaseImpl).execute(Mockito.any(PatchUserCommand.class));
    Mockito.verify(userResponseDtoMapper)
        .toUserResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK));
    Mockito.verify(clock).instant();
  }

  @Test
  void patchUserByUuidShouldCaptureRequestWhenIdempotencyKeyIsProvided() {
    final UUID userUuid = UUID.fromString("00000000-0000-0000-0000-000000000052");
    final UUID idempotencyKey = UUID.fromString("00000000-0000-0000-0000-000000000053");
    final UserPatchDto request = UserPatchDtoTestDataBuilder.builder().build().userPatchDto();
    final UserResponseDto response = new UserResponseDto();
    Mockito.when(httpServletRequest.getMethod()).thenReturn("PATCH");
    Mockito.when(httpServletRequest.getRequestURI()).thenReturn("/users/" + userUuid);
    Mockito.when(patchUserIdempotentUseCase.execute(Mockito.any()))
        .thenReturn(Optional.of(response));

    final UserResponseDto actual =
        userControllerAdapterImpl.patchUserByUuid(userUuid, request, idempotencyKey);

    final ArgumentCaptor<ExecuteIdempotentSynchronousCommand> commandCaptor =
        ArgumentCaptor.forClass(ExecuteIdempotentSynchronousCommand.class);
    Mockito.verify(patchUserIdempotentUseCase).execute(commandCaptor.capture());
    final ExecuteIdempotentSynchronousCommand<?, UserResponseDto> command =
        commandCaptor.getValue();
    final IdempotencyRequest<?> expectedSnapshot =
        IdempotencyRequestTestDataBuilder.<UserPatchDto>builder()
            .idempotencyId(idempotencyKey)
            .method("PATCH")
            .path("/users/" + userUuid)
            .body(request)
            .build()
            .idempotencyRequest();

    AssertionsForClassTypes.assertThat(actual).isSameAs(response);
    AssertionsForClassTypes.assertThat(command.requestSnapshot()).isEqualTo(expectedSnapshot);
    AssertionsForClassTypes.assertThat(command.resultType()).isEqualTo(UserResponseDto.class);
    AssertionsForClassTypes.assertThat(command.action()).isNotNull();
    AssertionsForClassTypes.assertThat(command.requestSnapshot().body()).isSameAs(request);
  }

  @Test
  void patchUserByUuidShouldPropagateResourceNotFoundExceptionWhenUserNotFound() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = HttpStatus.NOT_FOUND.getReasonPhrase();

    Mockito.when(patchUserUseCaseImpl.execute(Mockito.any(PatchUserCommand.class)))
        .thenThrow(new ResourceNotFoundException(errorMessage, FailureType.NON_RETRYABLE));

    AssertionsForClassTypes.assertThatThrownBy(
            () ->
                userControllerAdapterImpl.patchUserByUuid(
                    user.getId(), UserPatchDtoTestDataBuilder.builder().build().userPatchDto()))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage(errorMessage);

    Mockito.verify(userRequestDtoMapper)
        .toPatchUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(patchUserUseCaseImpl).execute(Mockito.any(PatchUserCommand.class));
  }

  @Test
  void patchUserByUuidShouldPropagateIllegalArgumentExceptionWhenInvalidInput() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = "Invalid patch";

    Mockito.when(patchUserUseCaseImpl.execute(Mockito.any(PatchUserCommand.class)))
        .thenThrow(new IllegalArgumentException(errorMessage));

    AssertionsForClassTypes.assertThatThrownBy(
            () ->
                userControllerAdapterImpl.patchUserByUuid(
                    user.getId(), UserPatchDtoTestDataBuilder.builder().build().userPatchDto()))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage(errorMessage);

    Mockito.verify(userRequestDtoMapper)
        .toPatchUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(patchUserUseCaseImpl).execute(Mockito.any(PatchUserCommand.class));
  }

  @Test
  void patchUserByUuidShouldPropagateDomainExceptionWhenDomainExceptionOccurs() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = "domain exception";

    Mockito.when(patchUserUseCaseImpl.execute(Mockito.any(PatchUserCommand.class)))
        .thenThrow(new DomainException(errorMessage, FailureType.NON_RETRYABLE));

    AssertionsForClassTypes.assertThatThrownBy(
            () ->
                userControllerAdapterImpl.patchUserByUuid(
                    user.getId(), UserPatchDtoTestDataBuilder.builder().build().userPatchDto()))
        .isInstanceOf(DomainException.class)
        .hasMessage(errorMessage);

    Mockito.verify(userRequestDtoMapper)
        .toPatchUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(patchUserUseCaseImpl).execute(Mockito.any(PatchUserCommand.class));
  }

  @Test
  void patchUserByUuidShouldPropagateRuntimeExceptionWhenUnexpectedExceptionOccurs() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = "Unexpected error";

    Mockito.when(patchUserUseCaseImpl.execute(Mockito.any(PatchUserCommand.class)))
        .thenThrow(new RuntimeException(errorMessage));

    AssertionsForClassTypes.assertThatThrownBy(
            () ->
                userControllerAdapterImpl.patchUserByUuid(
                    user.getId(), UserPatchDtoTestDataBuilder.builder().build().userPatchDto()))
        .isInstanceOf(RuntimeException.class)
        .hasMessage(errorMessage);

    Mockito.verify(userRequestDtoMapper)
        .toPatchUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(patchUserUseCaseImpl).execute(Mockito.any(PatchUserCommand.class));
  }

  @Test
  void headUserByUuidShouldReturnOkWhenUserExists() {
    final User user = UserTestDataBuilder.builder().build().user();

    AssertionsForClassTypes.assertThatCode(
            () -> userControllerAdapterImpl.headUserByUuid(user.getId()))
        .doesNotThrowAnyException();

    Mockito.verify(userRequestDtoMapper).toUserExistsQuery(user.getId());
    Mockito.verify(userExistsUseCaseImpl).query(Mockito.any(UserExistsQuery.class));
  }

  @Test
  void headUserByUuidShouldPropagateResourceNotFoundExceptionWhenUserNotFound() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = HttpStatus.NOT_FOUND.getReasonPhrase();

    Mockito.when(userExistsUseCaseImpl.query(Mockito.any(UserExistsQuery.class)))
        .thenThrow(new ResourceNotFoundException(errorMessage, FailureType.NON_RETRYABLE));

    AssertionsForClassTypes.assertThatThrownBy(
            () -> userControllerAdapterImpl.headUserByUuid(user.getId()))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage(errorMessage);

    Mockito.verify(userRequestDtoMapper).toUserExistsQuery(user.getId());
    Mockito.verify(userExistsUseCaseImpl).query(Mockito.any(UserExistsQuery.class));
  }

  @Test
  void headUserByUuidShouldPropagateDomainExceptionWhenDomainExceptionOccurs() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = "domain exception";

    Mockito.when(userExistsUseCaseImpl.query(Mockito.any(UserExistsQuery.class)))
        .thenThrow(new DomainException(errorMessage, FailureType.NON_RETRYABLE));

    AssertionsForClassTypes.assertThatThrownBy(
            () -> userControllerAdapterImpl.headUserByUuid(user.getId()))
        .isInstanceOf(DomainException.class)
        .hasMessage(errorMessage);

    Mockito.verify(userRequestDtoMapper).toUserExistsQuery(user.getId());
    Mockito.verify(userExistsUseCaseImpl).query(Mockito.any(UserExistsQuery.class));
  }

  @Test
  void headUserByUuidShouldPropagateRuntimeExceptionWhenUnexpectedExceptionOccurs() {
    final User user = UserTestDataBuilder.builder().build().user();
    final String errorMessage = "Unexpected error";

    Mockito.when(userExistsUseCaseImpl.query(Mockito.any(UserExistsQuery.class)))
        .thenThrow(new RuntimeException(errorMessage));

    AssertionsForClassTypes.assertThatThrownBy(
            () -> userControllerAdapterImpl.headUserByUuid(user.getId()))
        .isInstanceOf(RuntimeException.class)
        .hasMessage(errorMessage);

    Mockito.verify(userRequestDtoMapper).toUserExistsQuery(user.getId());
    Mockito.verify(userExistsUseCaseImpl).query(Mockito.any(UserExistsQuery.class));
  }

  @Test
  void getAllUsersShouldReturnOkWithCustomPagination() {
    final User user = UserTestDataBuilder.builder().build().user();
    final Integer page = 1;
    final Integer size = 10;
    final int totalPages = 5;
    final long totalElements = 50L;

    Mockito.when(getAllUsersUseCaseImpl.query(Mockito.any(GetUsersFilteredQuery.class)))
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
            userResponseDtoMapper.toUsersResponseDto(
                Mockito.any(), Mockito.any(OffsetDateTime.class)))
        .thenReturn(responseExpected);

    final UsersResponseDto response = userControllerAdapterImpl.getAllUsers(null, null, page, size);

    AssertionsForClassTypes.assertThat(response)
        .usingRecursiveComparison()
        .isEqualTo(responseExpected);

    Mockito.verify(userRequestDtoMapper)
        .toGetAllUserQuery(
            null,
            null,
            PaginationVoTestDataBuilder.builder().page(page).size(size).build().paginationVo());
    Mockito.verify(getAllUsersUseCaseImpl).query(Mockito.any(GetUsersFilteredQuery.class));
    Mockito.verify(userResponseDtoMapper)
        .toUsersResponseDto(
            Mockito.<PaginationResultVo<User>>any(),
            Mockito.eq(OffsetDateTime.now(TestTime.FIXED_CLOCK)));
    Mockito.verify(clock).instant();
  }

  @Test
  void getAllUsersShouldPropagateInvalidValueExceptionWhenDomainExceptionOccurs() {
    final String errorMessage = ExceptionMessage.EMAIL_NO_ALLOWED_MESSAGE + "blocked@banned.com";

    Mockito.when(getAllUsersUseCaseImpl.query(Mockito.any(GetUsersFilteredQuery.class)))
        .thenThrow(new InvalidValueException(errorMessage, FailureType.NON_RETRYABLE));

    AssertionsForClassTypes.assertThatThrownBy(
            () -> userControllerAdapterImpl.getAllUsers(null, null, 0, 100))
        .isInstanceOf(InvalidValueException.class)
        .hasMessage(errorMessage);

    Mockito.verify(getAllUsersUseCaseImpl).query(Mockito.any(GetUsersFilteredQuery.class));
  }

  @Test
  void getAllUsersShouldPropagateRuntimeExceptionWhenUnexpectedExceptionOccurs() {
    final String errorMessage = "Unexpected error";

    Mockito.when(getAllUsersUseCaseImpl.query(Mockito.any(GetUsersFilteredQuery.class)))
        .thenThrow(new RuntimeException(errorMessage));

    AssertionsForClassTypes.assertThatThrownBy(
            () -> userControllerAdapterImpl.getAllUsers(null, null, 0, 100))
        .isInstanceOf(RuntimeException.class)
        .hasMessage(errorMessage);

    Mockito.verify(getAllUsersUseCaseImpl).query(Mockito.any(GetUsersFilteredQuery.class));
  }
}
