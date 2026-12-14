package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.integration.controller.user.impl;

import com.architecture.hexagonal.domain.databuilder.model.entity.user.UserTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.time.TestTime;
import com.architecture.hexagonal.domain.databuilder.model.vo.pagination.PaginationVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationResultVo;
import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.application.model.command.user.DeleteUserCommand;
import com.architecture.hexagonal.application.model.command.idempotency.ExecuteIdempotentSynchronousCommand;
import com.architecture.hexagonal.application.model.query.user.FindUserByUserIdQuery;
import com.architecture.hexagonal.application.model.query.user.GetUsersFilteredQuery;
import com.architecture.hexagonal.application.model.command.user.PatchUserCommand;
import com.architecture.hexagonal.application.model.command.user.UpdateUserCommand;
import com.architecture.hexagonal.application.model.query.user.UserExistsQuery;
import com.architecture.hexagonal.application.usecase.idempotency.process.impl.ProcessIdempotentSynchronousUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.create.impl.CreateUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.delete.impl.DeleteUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.patch.impl.PatchUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.command.update.impl.UpdateUserUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.query.exists.impl.UserExistsUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.query.findbyid.impl.FindUserByUserIdUseCaseImpl;
import com.architecture.hexagonal.application.usecase.user.query.getall.impl.GetAllUsersUseCaseImpl;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.controller.user.impl.UserControllerImpl;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.adapter.user.impl.UserControllerAdapterImpl;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.config.RestClockConfig.RestBeanNaming;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.integration.resources.user.UserRequestResource;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.user.*;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.model.vo.exception.FailureType;
import com.architecture.hexagonal.domain.exception.ResourceNotFoundException;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.config.TestApplication;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.ResponseErrorDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserCreateDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserPatchDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserResponseDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserUpdateDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.ResponsePaginationDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UsersResponseDto;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.resources.user.UserResponseResource;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto.ResponseErrorDtoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto.UsersResponseDtoTestDataBuilder;
import java.time.Clock;
import java.util.Collections;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.autoconfigure.json.AutoConfigureJsonTesters;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@SpringBootTest(classes = UserControllerImpl.class)
@AutoConfigureMockMvc
@AutoConfigureJsonTesters
@ContextConfiguration(classes = TestApplication.class)
@Import({
  UserRequestResource.class,
  UserResponseResource.class,
  UserControllerAdapterImpl.class
})
class UserControllerImplTestIT {

  @Autowired
  MockMvc mockMvc;

  @Autowired
  JacksonTester<UsersResponseDto> usersResponseDtoJson;

  @Autowired
  JacksonTester<UserResponseDto> userResponseDtoJson;

  @Autowired
  JacksonTester<UserCreateDto> userCreateDtoJson;

  @Autowired
  JacksonTester<UserUpdateDto> userUpdateDtoJson;

  @Autowired
  JacksonTester<UserPatchDto> userPatchDtoJson;

  @Autowired
  JacksonTester<ResponseErrorDto> responseErrorDtoJson;

  @Autowired
  UserRequestResource userRequestResource;

  @Autowired
  UserResponseResource userResponseResource;

  @MockitoSpyBean
  UserControllerImpl userControllerImpl;

  @MockitoSpyBean
  UserControllerAdapterImpl userControllerAdapterImpl;

  @MockitoBean CreateUserUseCaseImpl createUserUseCaseImpl;
  @MockitoBean
  ProcessIdempotentSynchronousUseCaseImpl<UserResponseDto> processIdempotentSynchronousUseCaseImpl;
  @MockitoBean DeleteUserUseCaseImpl deleteUserUseCaseImpl;
  @MockitoBean UpdateUserUseCaseImpl updateUserUseCaseImpl;
  @MockitoBean PatchUserUseCaseImpl patchUserUseCaseImpl;
  @MockitoBean FindUserByUserIdUseCaseImpl findUserByUserIdUseCaseImpl;
  @MockitoBean UserExistsUseCaseImpl userExistsUseCaseImpl;
  @MockitoBean GetAllUsersUseCaseImpl getAllUsersUseCaseImpl;

  @MockitoSpyBean UserRequestDtoMapper userRequestDtoMapper;
  @MockitoSpyBean UserResponseDtoMapper userResponseDtoMapper;

  @MockitoSpyBean
  @Qualifier(RestBeanNaming.REST_CLOCK)
  Clock clock;

  @Test
  void getAllUsersShouldReturnOkWhenUsersExist() throws Exception {
    final UsersResponseDto getAllUsersResponse = usersResponseDtoJson
        .readObject(userResponseResource.getAllUsers);

    final String host = "";
    final Boolean blockEmail = false;

    final User user = UserTestDataBuilder.builder().build().user();

    Mockito.when(clock.instant()).thenReturn(TestTime.FIXED_INSTANT);
    Mockito.when(
        getAllUsersUseCaseImpl.query(Mockito.any(GetUsersFilteredQuery.class)))
        .thenReturn(PaginationResultVo.<User>builder()
            .data(Collections.singletonList(user))
            .page(0)
            .size(100)
            .totalElements(1L)
            .totalPages(1)
            .build());

    mockMvc.perform(
            MockMvcRequestBuilders.get("/users")
                .queryParam("host",host)
                .queryParam("blockEmail", String.valueOf(blockEmail))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(MockMvcResultMatchers.content()
            .json(usersResponseDtoJson.write(getAllUsersResponse).getJson()));

    Mockito.verify(userControllerImpl).getAllUsers(host, blockEmail, 0, 100);
    Mockito.verify(userRequestDtoMapper).toGetAllUserQuery(host, blockEmail, PaginationVoTestDataBuilder.builder().build().paginationVo());
    Mockito.verify(getAllUsersUseCaseImpl).query(Mockito.any(GetUsersFilteredQuery.class));
    Mockito.verify(userResponseDtoMapper).toUserReadDto(user);
  }

  @Test
  void createUserShouldReturnOkWhenRequestIsValid() throws Exception {
    final UUID idempotencyKey = UUID.fromString("00000000-0000-0000-0000-000000000061");
    final UserCreateDto createUserRequest = userCreateDtoJson
        .readObject(userRequestResource.createUser);
    final UserResponseDto createUserResponse = userResponseDtoJson
        .readObject(userResponseResource.createUser);

    Mockito.when(processIdempotentSynchronousUseCaseImpl.execute(Mockito.any()))
        .thenReturn(createUserResponse);

    mockMvc.perform(
            MockMvcRequestBuilders.post("/users")
                .header("Idempotency-Key", idempotencyKey)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(userCreateDtoJson.write(createUserRequest).getJson()))
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(MockMvcResultMatchers.content()
            .json(userResponseDtoJson.write(createUserResponse).getJson()));

    Mockito.verify(userControllerImpl).createUser(createUserRequest, idempotencyKey);
    Mockito.verify(userControllerAdapterImpl).createUser(createUserRequest, idempotencyKey);
    Mockito.verify(processIdempotentSynchronousUseCaseImpl)
        .execute(
            Mockito.argThat(
                command ->
                    command.requestSnapshot().idempotencyId().equals(idempotencyKey)
                        && command.resultType().equals(UserResponseDto.class)
                    && command.requestSnapshot().method().equals("POST")
                    && command.requestSnapshot().path().equals("/users")
                    && command
                        .requestSnapshot()
                        .body()
                        .email()
                        .equals(createUserRequest.getEmail())
                        && command.action() != null));
  }

  @Test
  void createUserShouldReturnOkWhenIdempotencyKeyIsOmitted() throws Exception {
    final UserCreateDto createUserRequest =
        userCreateDtoJson.readObject(userRequestResource.createUser);
    final UserResponseDto createUserResponse =
        userResponseDtoJson.readObject(userResponseResource.createUser);
    final User user = UserTestDataBuilder.builder().build().user();

    Mockito.when(clock.instant()).thenReturn(TestTime.FIXED_INSTANT);
    Mockito.when(createUserUseCaseImpl.execute(Mockito.any(CreateUserCommand.class)))
        .thenReturn(user);

    mockMvc
        .perform(
            MockMvcRequestBuilders.post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(userCreateDtoJson.write(createUserRequest).getJson()))
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(
            MockMvcResultMatchers.content()
                .json(userResponseDtoJson.write(createUserResponse).getJson()));

    Mockito.verify(userControllerImpl).createUser(createUserRequest, null);
    Mockito.verifyNoInteractions(processIdempotentSynchronousUseCaseImpl);
    Mockito.verify(createUserUseCaseImpl).execute(Mockito.any(CreateUserCommand.class));
  }

  @Test
  void getAllUsersShouldReturnOkWhenCustomPaginationIsProvided() throws Exception {
    final Integer page = 1;
    final Integer size = 10;
    final long totalElements = 50L;
    final int totalPages = 5;

    final User user = UserTestDataBuilder.builder().build().user();

    Mockito.when(clock.instant()).thenReturn(TestTime.FIXED_INSTANT);
    Mockito.when(
        getAllUsersUseCaseImpl.query(Mockito.any(GetUsersFilteredQuery.class)))
        .thenReturn(PaginationResultVo.<User>builder()
            .data(Collections.singletonList(user))
            .page(page)
            .size(size)
            .totalElements(totalElements)
            .totalPages(totalPages)
            .build());

    final UsersResponseDto expectedBody = UsersResponseDtoTestDataBuilder.builder().build().usersResponseDto();
    expectedBody.setPagination(new ResponsePaginationDto()
        .page(page)
        .size(size)
        .totalElements(totalElements)
        .totalPages(totalPages));

    mockMvc.perform(
            MockMvcRequestBuilders.get("/users")
                .queryParam("page", String.valueOf(page))
                .queryParam("size", String.valueOf(size))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(MockMvcResultMatchers.content()
            .json(usersResponseDtoJson.write(expectedBody).getJson()));
    Mockito.verify(userControllerImpl).getAllUsers(null, null, page, size);
    Mockito.verify(userRequestDtoMapper).toGetAllUserQuery(
        null, null, PaginationVoTestDataBuilder.builder().page(page).size(size).build().paginationVo());
    Mockito.verify(getAllUsersUseCaseImpl).query(Mockito.any(GetUsersFilteredQuery.class));
  }

  @Test
  void getUserByUuidShouldReturnOkWhenUserExists() throws Exception {
    final UserResponseDto getUserByUuidResponse = userResponseDtoJson
        .readObject(userResponseResource.getUserByUuid);

    final User user = UserTestDataBuilder
        .builder()
        .build()
        .user();

    Mockito.when(clock.instant()).thenReturn(TestTime.FIXED_INSTANT);
    Mockito.when(
        findUserByUserIdUseCaseImpl.query(Mockito.any(FindUserByUserIdQuery.class)))
        .thenReturn(user);

    mockMvc.perform(
            MockMvcRequestBuilders.get("/users/{userUuid}", user.userId())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(MockMvcResultMatchers.content()
            .json(userResponseDtoJson.write(getUserByUuidResponse).getJson()));

    Mockito.verify(userControllerImpl).getUserByUuid(user.userId());
    Mockito.verify(userRequestDtoMapper).toFindUserByUserIdQuery(user.userId());
    Mockito.verify(findUserByUserIdUseCaseImpl).query(Mockito.any(FindUserByUserIdQuery.class));
    Mockito.verify(userResponseDtoMapper).toUserReadDto(user);
    Mockito.verify(clock).instant();
  }

  @Test
  void deleteUserByUuidShouldReturnOkWhenUserExists() throws Exception {
    final UserResponseDto deleteUserByUuidResponse = userResponseDtoJson
        .readObject(userResponseResource.deleteUserByUuid);

    final User user = UserTestDataBuilder
        .builder()
        .build()
        .user();

    Mockito.when(clock.instant()).thenReturn(TestTime.FIXED_INSTANT);
    Mockito.when(
        deleteUserUseCaseImpl.execute(Mockito.any(DeleteUserCommand.class)))
        .thenReturn(user);

    mockMvc.perform(
            MockMvcRequestBuilders.delete("/users/{userUuid}", user.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(MockMvcResultMatchers.content()
            .json(userResponseDtoJson.write(deleteUserByUuidResponse).getJson()));

    Mockito.verify(userControllerImpl).deleteUserByUuid(user.getId());
    Mockito.verify(userRequestDtoMapper).toDeleteUserCommand(user.getId());
    Mockito.verify(deleteUserUseCaseImpl).execute(Mockito.any(DeleteUserCommand.class));
    Mockito.verify(userResponseDtoMapper).toUserReadDto(user);
    Mockito.verify(clock).instant();
  }

  @Test
  void updateUserByUuidShouldReturnOkWhenRequestIsValid() throws Exception {
    final UserUpdateDto updateUserByUuidRequest = userUpdateDtoJson
        .readObject(userRequestResource.updateUserByUuid);
    final UserResponseDto updateUserByUuidResponse = userResponseDtoJson
        .readObject(userResponseResource.updateUserByUuid);

    final User user = UserTestDataBuilder
        .builder()
        .build()
        .user();

    Mockito.when(clock.instant()).thenReturn(TestTime.FIXED_INSTANT);
    Mockito.when(
        updateUserUseCaseImpl.execute(Mockito.any(UpdateUserCommand.class)))
        .thenReturn(user);

    mockMvc.perform(
            MockMvcRequestBuilders.put("/users/{userUuid}", user.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(userUpdateDtoJson.write(updateUserByUuidRequest).getJson()))
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(MockMvcResultMatchers.content()
            .json(userResponseDtoJson.write(updateUserByUuidResponse).getJson()));

    Mockito.verify(userControllerImpl).updateUserByUuid(user.getId(), updateUserByUuidRequest);
    Mockito.verify(userRequestDtoMapper)
        .toUpdateUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(updateUserUseCaseImpl).execute(Mockito.any(UpdateUserCommand.class));
    Mockito.verify(userResponseDtoMapper).toUserReadDto(user);
    Mockito.verify(clock).instant();
  }

  @Test
  void patchUserByUuidShouldReturnOkWhenRequestIsValid() throws Exception {
    final UserPatchDto patchUserByUuidRequest = userPatchDtoJson
        .readObject(userRequestResource.patchUserByUuid);
    final UserResponseDto patchUserByUuidResponse = userResponseDtoJson
        .readObject(userResponseResource.patchUserByUuid);

    final User user = UserTestDataBuilder
        .builder()
        .build()
        .user();

    Mockito.when(clock.instant()).thenReturn(TestTime.FIXED_INSTANT);
    Mockito.when(
        patchUserUseCaseImpl.execute(Mockito.any(PatchUserCommand.class)))
        .thenReturn(user);

    mockMvc.perform(
            MockMvcRequestBuilders.patch("/users/{userUuid}", user.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(userPatchDtoJson.write(patchUserByUuidRequest).getJson()))
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(MockMvcResultMatchers.content()
            .json(userResponseDtoJson.write(patchUserByUuidResponse).getJson()));

    Mockito.verify(userControllerImpl)
        .patchUserByUuid(user.getId(), patchUserByUuidRequest, null);
    Mockito.verify(userControllerAdapterImpl)
        .patchUserByUuid(user.getId(), patchUserByUuidRequest, null);
    Mockito.verify(userRequestDtoMapper)
        .toPatchUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(patchUserUseCaseImpl).execute(Mockito.any(PatchUserCommand.class));
    Mockito.verify(userResponseDtoMapper).toUserReadDto(user);
    Mockito.verify(clock).instant();
  }

  @Test
  void patchUserByUuidShouldCaptureRequestWhenIdempotencyKeyIsProvided() throws Exception {
    final UUID idempotencyKey = UUID.fromString("00000000-0000-0000-0000-000000000062");
    final UserPatchDto patchUserByUuidRequest =
        userPatchDtoJson.readObject(userRequestResource.patchUserByUuid);
    final UserResponseDto patchUserByUuidResponse =
        userResponseDtoJson.readObject(userResponseResource.patchUserByUuid);
    final UUID userUuid = UUID.fromString("00000000-0000-0000-0000-000000000063");

    Mockito.when(processIdempotentSynchronousUseCaseImpl.execute(Mockito.any()))
        .thenReturn(patchUserByUuidResponse);

    mockMvc
        .perform(
            MockMvcRequestBuilders.patch("/users/{userUuid}", userUuid)
                .header("Idempotency-Key", idempotencyKey)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(userPatchDtoJson.write(patchUserByUuidRequest).getJson()))
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(
            MockMvcResultMatchers.content()
                .json(userResponseDtoJson.write(patchUserByUuidResponse).getJson()));

    Mockito.verify(userControllerImpl)
        .patchUserByUuid(userUuid, patchUserByUuidRequest, idempotencyKey);
    Mockito.verify(userControllerAdapterImpl)
        .patchUserByUuid(userUuid, patchUserByUuidRequest, idempotencyKey);
    Mockito.verify(processIdempotentSynchronousUseCaseImpl)
        .execute(
            Mockito.argThat(
                command ->
                    command.requestSnapshot().idempotencyId().equals(idempotencyKey)
                        && command.resultType().equals(UserResponseDto.class)
                        && command.requestSnapshot().method().equals("PATCH")
                        && command.requestSnapshot().path().equals("/users/" + userUuid)
                        && command
                            .requestSnapshot()
                            .body()
                            .email()
                            .equals(patchUserByUuidRequest.getEmail())
                        && command.action() != null));
  }

  @Test
  void headUserByUuidShouldReturnOkWhenUserExists() throws Exception {
    final User user = UserTestDataBuilder
        .builder()
        .build()
        .user();

    mockMvc.perform(
            MockMvcRequestBuilders.head("/users/{userUuid}", user.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(MockMvcResultMatchers.content().string(""));

    Mockito.verify(userRequestDtoMapper).toUserExistsQuery(user.getId());
    Mockito.verify(userExistsUseCaseImpl).query(Mockito.any(UserExistsQuery.class));
  }

  @Test
  void getUserByUuidShouldReturn404WhenUserNotFound() throws Exception {
    final User user = UserTestDataBuilder.builder().build().user();
    final ResponseErrorDto expected = ResponseErrorDtoTestDataBuilder.builder()
        .status(HttpStatus.NOT_FOUND.value())
        .title(HttpStatus.NOT_FOUND.getReasonPhrase())
        .detail(ExceptionMessage.NOT_FOUND_DATA_MESSAGE + user.getId())
        .build()
        .responseErrorDto();

    Mockito.when(clock.instant()).thenReturn(TestTime.FIXED_INSTANT);
    Mockito.when(
        findUserByUserIdUseCaseImpl.query(Mockito.any(FindUserByUserIdQuery.class)))
        .thenThrow(new ResourceNotFoundException(
            ExceptionMessage.NOT_FOUND_DATA_MESSAGE + user.getId(), FailureType.NON_RETRYABLE));

    mockMvc.perform(
            MockMvcRequestBuilders.get("/users/{userUuid}", user.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(MockMvcResultMatchers.status().isNotFound())
        .andExpect(MockMvcResultMatchers.content()
            .json(responseErrorDtoJson.write(expected).getJson()));

    Mockito.verify(userControllerImpl).getUserByUuid(user.getId());
    Mockito.verify(findUserByUserIdUseCaseImpl).query(Mockito.any(FindUserByUserIdQuery.class));
    Mockito.verify(clock).instant();
  }

  @Test
  void deleteUserByUuidShouldReturn404WhenUserNotFound() throws Exception {
    final User user = UserTestDataBuilder.builder().build().user();
    final ResponseErrorDto expected = ResponseErrorDtoTestDataBuilder.builder()
        .status(HttpStatus.NOT_FOUND.value())
        .title(HttpStatus.NOT_FOUND.getReasonPhrase())
        .detail(ExceptionMessage.NOT_FOUND_DATA_MESSAGE + user.getId())
        .build()
        .responseErrorDto();

    Mockito.when(clock.instant()).thenReturn(TestTime.FIXED_INSTANT);
    Mockito.when(
        deleteUserUseCaseImpl.execute(Mockito.any(DeleteUserCommand.class)))
        .thenThrow(new ResourceNotFoundException(
            ExceptionMessage.NOT_FOUND_DATA_MESSAGE + user.getId(), FailureType.NON_RETRYABLE));

    mockMvc.perform(
            MockMvcRequestBuilders.delete("/users/{userUuid}", user.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(MockMvcResultMatchers.status().isNotFound())
        .andExpect(MockMvcResultMatchers.content()
            .json(responseErrorDtoJson.write(expected).getJson()));

    Mockito.verify(userControllerImpl).deleteUserByUuid(user.getId());
    Mockito.verify(deleteUserUseCaseImpl).execute(Mockito.any(DeleteUserCommand.class));
    Mockito.verify(clock).instant();
  }

  @Test
  void createUserShouldReturn400WhenEmailIsInvalid() throws Exception {
    final UUID idempotencyKey = UUID.fromString("00000000-0000-0000-0000-000000000064");
    final UserCreateDto createUserRequest = userCreateDtoJson
        .readObject(userRequestResource.createUser);
    final ResponseErrorDto expected = ResponseErrorDtoTestDataBuilder.builder()
        .status(HttpStatus.BAD_REQUEST.value())
        .title(HttpStatus.BAD_REQUEST.getReasonPhrase())
        .detail(ExceptionMessage.INVALID_EMAIL_FORMAT)
        .build()
        .responseErrorDto();

    Mockito.when(clock.instant()).thenReturn(TestTime.FIXED_INSTANT);
    Mockito.when(processIdempotentSynchronousUseCaseImpl.execute(Mockito.any()))
        .thenThrow(new IllegalArgumentException(ExceptionMessage.INVALID_EMAIL_FORMAT));

    mockMvc.perform(
            MockMvcRequestBuilders.post("/users")
                .header("Idempotency-Key", idempotencyKey)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(userCreateDtoJson.write(createUserRequest).getJson()))
        .andExpect(MockMvcResultMatchers.status().isBadRequest())
        .andExpect(MockMvcResultMatchers.content()
            .json(responseErrorDtoJson.write(expected).getJson()));

    Mockito.verify(userControllerImpl).createUser(Mockito.any(), Mockito.eq(idempotencyKey));
    Mockito.verify(processIdempotentSynchronousUseCaseImpl).execute(Mockito.any());
    Mockito.verify(clock).instant();
  }

}
