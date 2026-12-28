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
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.CreateUser200ResponseDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.CreateUserRequestDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.GetAllUsers200ResponseAllOfPaginationDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.GetAllUsers200ResponseDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.PatchUserByUuidRequestDto;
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
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto.CreateUser200ResponseDtoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto.CreateUserRequestDtoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto.GetAllUsers200ResponseAllOfDataInnerDtoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto.GetAllUsers200ResponseDtoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto.PatchUserByUuidRequestDtoTestDataBuilder;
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
  private ProcessIdempotentSynchronousUseCaseImpl<CreateUserRequestDto, CreateUser200ResponseDto>
      createUserIdempotentUseCase;

  @Mock
  private ProcessIdempotentSynchronousUseCaseImpl<
          PatchUserByUuidRequestDto, CreateUser200ResponseDto>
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
      ProcessIdempotentSynchronousUseCaseImpl<CreateUserRequestDto, CreateUser200ResponseDto>
          create,
      ProcessIdempotentSynchronousUseCaseImpl<PatchUserByUuidRequestDto, CreateUser200ResponseDto>
          patch) {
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

    final GetAllUsers200ResponseDto expectedBody =
        GetAllUsers200ResponseDtoTestDataBuilder.builder().build().usersResponseDto();
    expectedBody.setPagination(
        new GetAllUsers200ResponseAllOfPaginationDto()
            .page(page)
            .size(size)
            .totalElements(totalElements)
            .totalPages(totalPages));
    final GetAllUsers200ResponseDto responseExpected = expectedBody;
    Mockito.when(
            userResponseDtoMapper.toGetAllUsers200ResponseDto(
                Mockito.any(), Mockito.any(OffsetDateTime.class)))
        .thenReturn(responseExpected);

    final GetAllUsers200ResponseDto response =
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
        .toGetAllUsers200ResponseDto(
            Mockito.<PaginationResultVo<User>>any(),
            Mockito.eq(OffsetDateTime.now(TestTime.FIXED_CLOCK)));
    Mockito.verify(clock).instant();
  }

  @Test
  void createUserShouldReturnOkWhenRequestIsValid() {
    final User user = UserTestDataBuilder.builder().build().user();
    final CreateUserRequestDto createUserDto =
        CreateUserRequestDtoTestDataBuilder.builder().build().createUserRequestDto();

    Mockito.when(createUserUseCaseImpl.execute(Mockito.any(CreateUserCommand.class)))
        .thenReturn(user);

    final CreateUser200ResponseDto responseExpected =
        CreateUser200ResponseDtoTestDataBuilder.builder().build().userResponseDto();
    Mockito.when(
            userResponseDtoMapper.toCreateUser200ResponseDto(
                user, OffsetDateTime.now(TestTime.FIXED_CLOCK)))
        .thenReturn(responseExpected);

    final CreateUser200ResponseDto response =
        userControllerAdapterImpl.createUser(createUserDto, null);

    AssertionsForClassTypes.assertThat(response)
        .usingRecursiveComparison()
        .isEqualTo(responseExpected);

    Mockito.verify(userRequestDtoMapper).toCreateUserCommand(createUserDto);
    Mockito.verify(createUserUseCaseImpl).execute(Mockito.any(CreateUserCommand.class));
    Mockito.verify(userResponseDtoMapper)
        .toCreateUser200ResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK));
    Mockito.verify(clock).instant();
  }

  @Test
  void createUserShouldFingerprintAndCaptureTheRequest() {
    final UUID idempotencyKey = UUID.fromString("00000000-0000-0000-0000-000000000051");
    final CreateUser200ResponseDto response = new CreateUser200ResponseDto();
    final CreateUserRequestDto firstRequest =
        CreateUserRequestDtoTestDataBuilder.builder().build().createUserRequestDto();
    final CreateUserRequestDto secondRequest =
        CreateUserRequestDtoTestDataBuilder.builder()
            .name("Different User")
            .build()
            .createUserRequestDto();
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
        IdempotencyRequestTestDataBuilder.<CreateUserRequestDto>builder()
            .idempotencyId(idempotencyKey)
            .method("POST")
            .path("/users")
            .body(firstRequest)
            .build()
            .idempotencyRequest();
    final IdempotencyRequest<?> expectedSecondSnapshot =
        IdempotencyRequestTestDataBuilder.<CreateUserRequestDto>builder()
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
    final CreateUserRequestDto createUserDto =
        CreateUserRequestDtoTestDataBuilder.builder().build().createUserRequestDto();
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
    final CreateUserRequestDto createUserDto =
        CreateUserRequestDtoTestDataBuilder.builder().build().createUserRequestDto();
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
    final CreateUserRequestDto createUserDto =
        CreateUserRequestDtoTestDataBuilder.builder().build().createUserRequestDto();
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

    final CreateUser200ResponseDto responseExpected =
        CreateUser200ResponseDtoTestDataBuilder.builder().build().userResponseDto();
    Mockito.when(
            userResponseDtoMapper.toCreateUser200ResponseDto(
                user, OffsetDateTime.now(TestTime.FIXED_CLOCK)))
        .thenReturn(responseExpected);

    final CreateUser200ResponseDto response = userControllerAdapterImpl.getUserByUuid(user.getId());

    AssertionsForClassTypes.assertThat(response)
        .usingRecursiveComparison()
        .isEqualTo(responseExpected);

    Mockito.verify(userRequestDtoMapper).toFindUserByUserIdQuery(user.getId());
    Mockito.verify(findUserByUserIdUseCaseImpl).query(Mockito.any(FindUserByUserIdQuery.class));
    Mockito.verify(userResponseDtoMapper)
        .toCreateUser200ResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK));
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

    final CreateUser200ResponseDto responseExpected =
        CreateUser200ResponseDtoTestDataBuilder.builder().build().userResponseDto();
    Mockito.when(
            userResponseDtoMapper.toCreateUser200ResponseDto(
                user, OffsetDateTime.now(TestTime.FIXED_CLOCK)))
        .thenReturn(responseExpected);

    final CreateUser200ResponseDto response =
        userControllerAdapterImpl.deleteUserByUuid(user.getId());

    AssertionsForClassTypes.assertThat(response)
        .usingRecursiveComparison()
        .isEqualTo(responseExpected);

    Mockito.verify(userRequestDtoMapper).toDeleteUserCommand(user.getId());
    Mockito.verify(deleteUserUseCaseImpl).execute(Mockito.any(DeleteUserCommand.class));
    Mockito.verify(userResponseDtoMapper)
        .toCreateUser200ResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK));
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

    final CreateUser200ResponseDto responseExpected =
        CreateUser200ResponseDtoTestDataBuilder.builder().build().userResponseDto();
    Mockito.when(
            userResponseDtoMapper.toCreateUser200ResponseDto(
                user, OffsetDateTime.now(TestTime.FIXED_CLOCK)))
        .thenReturn(responseExpected);

    final CreateUser200ResponseDto response =
        userControllerAdapterImpl.updateUserByUuid(
            user.getId(),
            CreateUserRequestDtoTestDataBuilder.builder().build().createUserRequestDto());

    AssertionsForClassTypes.assertThat(response)
        .usingRecursiveComparison()
        .isEqualTo(responseExpected);

    Mockito.verify(userRequestDtoMapper)
        .toUpdateUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(updateUserUseCaseImpl).execute(Mockito.any(UpdateUserCommand.class));
    Mockito.verify(userResponseDtoMapper)
        .toCreateUser200ResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK));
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
                    user.getId(),
                    CreateUserRequestDtoTestDataBuilder.builder().build().createUserRequestDto()))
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
                    user.getId(),
                    CreateUserRequestDtoTestDataBuilder.builder().build().createUserRequestDto()))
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
                    user.getId(),
                    CreateUserRequestDtoTestDataBuilder.builder().build().createUserRequestDto()))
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
                    user.getId(),
                    CreateUserRequestDtoTestDataBuilder.builder().build().createUserRequestDto()))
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

    final CreateUser200ResponseDto responseExpected =
        CreateUser200ResponseDtoTestDataBuilder.builder()
            .userReadDto(
                GetAllUsers200ResponseAllOfDataInnerDtoTestDataBuilder.builder()
                    .build()
                    .userReadDto())
            .build()
            .userResponseDto();
    Mockito.when(
            userResponseDtoMapper.toCreateUser200ResponseDto(
                user, OffsetDateTime.now(TestTime.FIXED_CLOCK)))
        .thenReturn(responseExpected);

    final CreateUser200ResponseDto response =
        userControllerAdapterImpl.patchUserByUuid(
            user.getId(),
            PatchUserByUuidRequestDtoTestDataBuilder.builder().build().userPatchDto());

    AssertionsForClassTypes.assertThat(response)
        .usingRecursiveComparison()
        .isEqualTo(responseExpected);

    Mockito.verify(userRequestDtoMapper)
        .toPatchUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(patchUserUseCaseImpl).execute(Mockito.any(PatchUserCommand.class));
    Mockito.verify(userResponseDtoMapper)
        .toCreateUser200ResponseDto(user, OffsetDateTime.now(TestTime.FIXED_CLOCK));
    Mockito.verify(clock).instant();
  }

  @Test
  void patchUserByUuidShouldCaptureRequestWhenIdempotencyKeyIsProvided() {
    final UUID userUuid = UUID.fromString("00000000-0000-0000-0000-000000000052");
    final UUID idempotencyKey = UUID.fromString("00000000-0000-0000-0000-000000000053");
    final PatchUserByUuidRequestDto request =
        PatchUserByUuidRequestDtoTestDataBuilder.builder().build().userPatchDto();
    final CreateUser200ResponseDto response = new CreateUser200ResponseDto();
    Mockito.when(httpServletRequest.getMethod()).thenReturn("PATCH");
    Mockito.when(httpServletRequest.getRequestURI()).thenReturn("/users/" + userUuid);
    Mockito.when(patchUserIdempotentUseCase.execute(Mockito.any()))
        .thenReturn(Optional.of(response));

    final CreateUser200ResponseDto actual =
        userControllerAdapterImpl.patchUserByUuid(userUuid, request, idempotencyKey);

    final ArgumentCaptor<ExecuteIdempotentSynchronousCommand> commandCaptor =
        ArgumentCaptor.forClass(ExecuteIdempotentSynchronousCommand.class);
    Mockito.verify(patchUserIdempotentUseCase).execute(commandCaptor.capture());
    final ExecuteIdempotentSynchronousCommand<?, CreateUser200ResponseDto> command =
        commandCaptor.getValue();
    final IdempotencyRequest<?> expectedSnapshot =
        IdempotencyRequestTestDataBuilder.<PatchUserByUuidRequestDto>builder()
            .idempotencyId(idempotencyKey)
            .method("PATCH")
            .path("/users/" + userUuid)
            .body(request)
            .build()
            .idempotencyRequest();

    AssertionsForClassTypes.assertThat(actual).isSameAs(response);
    AssertionsForClassTypes.assertThat(command.requestSnapshot()).isEqualTo(expectedSnapshot);
    AssertionsForClassTypes.assertThat(command.resultType())
        .isEqualTo(CreateUser200ResponseDto.class);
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
                    user.getId(),
                    PatchUserByUuidRequestDtoTestDataBuilder.builder().build().userPatchDto()))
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
                    user.getId(),
                    PatchUserByUuidRequestDtoTestDataBuilder.builder().build().userPatchDto()))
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
                    user.getId(),
                    PatchUserByUuidRequestDtoTestDataBuilder.builder().build().userPatchDto()))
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
                    user.getId(),
                    PatchUserByUuidRequestDtoTestDataBuilder.builder().build().userPatchDto()))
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

    final GetAllUsers200ResponseDto expectedBody =
        GetAllUsers200ResponseDtoTestDataBuilder.builder().build().usersResponseDto();
    expectedBody.setPagination(
        new GetAllUsers200ResponseAllOfPaginationDto()
            .page(page)
            .size(size)
            .totalElements(totalElements)
            .totalPages(totalPages));
    final GetAllUsers200ResponseDto responseExpected = expectedBody;
    Mockito.when(
            userResponseDtoMapper.toGetAllUsers200ResponseDto(
                Mockito.any(), Mockito.any(OffsetDateTime.class)))
        .thenReturn(responseExpected);

    final GetAllUsers200ResponseDto response =
        userControllerAdapterImpl.getAllUsers(null, null, page, size);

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
        .toGetAllUsers200ResponseDto(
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
