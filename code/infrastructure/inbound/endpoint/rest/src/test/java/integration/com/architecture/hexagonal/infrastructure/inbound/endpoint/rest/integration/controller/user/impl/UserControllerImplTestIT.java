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
import com.architecture.hexagonal.domain.exception.IdempotencyRequestMismatchException;
import com.architecture.hexagonal.domain.model.vo.exception.FailureType;
import com.architecture.hexagonal.domain.exception.ResourceNotFoundException;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.config.TestApplication;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.constant.RestHeaderNames;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.constant.RestProblemDetailTypes;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.CreateUserRequestDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.PatchUserByUuidRequestDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.CreateUser200ResponseDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.GetAllUsers200ResponseAllOfPaginationDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.GetAllUsers200ResponseDto;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.resources.user.UserResponseResource;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto.GetAllUsers200ResponseDtoTestDataBuilder;
import java.time.Clock;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Optional;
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
  JacksonTester<GetAllUsers200ResponseDto> usersResponseDtoJson;

  @Autowired
  JacksonTester<CreateUser200ResponseDto> userResponseDtoJson;

  @Autowired
  JacksonTester<CreateUserRequestDto> userCreateDtoJson;

  @Autowired
  JacksonTester<CreateUserRequestDto> userUpdateDtoJson;

  @Autowired
  JacksonTester<PatchUserByUuidRequestDto> userPatchDtoJson;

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
  ProcessIdempotentSynchronousUseCaseImpl<CreateUserRequestDto, CreateUser200ResponseDto> createUserIdempotentUseCase;
  @MockitoBean
  ProcessIdempotentSynchronousUseCaseImpl<PatchUserByUuidRequestDto, CreateUser200ResponseDto> patchUserIdempotentUseCase;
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
    final GetAllUsers200ResponseDto getAllUsersResponse = usersResponseDtoJson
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

    Mockito.verify(userControllerImpl).getAllUsers(host, blockEmail, 0, 100, null);
    Mockito.verify(userRequestDtoMapper).toGetAllUserQuery(host, blockEmail, PaginationVoTestDataBuilder.builder().build().paginationVo());
    Mockito.verify(getAllUsersUseCaseImpl).query(Mockito.any(GetUsersFilteredQuery.class));
    Mockito.verify(userResponseDtoMapper).toUserReadDto(user);
  }

  @Test
  void createUserShouldReturnOkWhenRequestIsValid() throws Exception {
    final UUID idempotencyKey = UUID.fromString("00000000-0000-0000-0000-000000000061");
    final CreateUserRequestDto createUserRequest = userCreateDtoJson
        .readObject(userRequestResource.createUser);
    final CreateUser200ResponseDto createUserResponse = userResponseDtoJson
        .readObject(userResponseResource.createUser);

    Mockito.when(createUserIdempotentUseCase.execute(Mockito.any()))
        .thenReturn(Optional.of(createUserResponse));

    mockMvc.perform(
            MockMvcRequestBuilders.post("/users")
                .header("Idempotency-Key", idempotencyKey)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(userCreateDtoJson.write(createUserRequest).getJson()))
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(MockMvcResultMatchers.content()
            .json(userResponseDtoJson.write(createUserResponse).getJson()));

    Mockito.verify(userControllerImpl).createUser(createUserRequest, idempotencyKey, null);
    Mockito.verify(userControllerAdapterImpl)
        .createUser(createUserRequest, idempotencyKey);
    Mockito.verify(createUserIdempotentUseCase)
        .execute(
            Mockito.argThat(
                command ->
                    command.requestSnapshot().idempotencyId().equals(idempotencyKey)
                        && command.resultType().equals(CreateUser200ResponseDto.class)
                    && command.requestSnapshot().method().equals("POST")
                    && command.requestSnapshot().path().equals("/users")
                    && command.requestSnapshot().body()
                        .equals(createUserRequest)
                        && command.action() != null));
  }

  @Test
  void createUserShouldReturnOkWhenIdempotencyKeyIsOmitted() throws Exception {
    final CreateUserRequestDto createUserRequest =
        userCreateDtoJson.readObject(userRequestResource.createUser);
    final CreateUser200ResponseDto createUserResponse =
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

    Mockito.verify(userControllerImpl).createUser(createUserRequest, null, null);
    Mockito.verifyNoInteractions(createUserIdempotentUseCase);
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

    final GetAllUsers200ResponseDto expectedBody = GetAllUsers200ResponseDtoTestDataBuilder.builder().build().usersResponseDto();
    expectedBody.setPagination(new GetAllUsers200ResponseAllOfPaginationDto()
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
    Mockito.verify(userControllerImpl).getAllUsers(null, null, page, size, null);
    Mockito.verify(userRequestDtoMapper).toGetAllUserQuery(
        null, null, PaginationVoTestDataBuilder.builder().page(page).size(size).build().paginationVo());
    Mockito.verify(getAllUsersUseCaseImpl).query(Mockito.any(GetUsersFilteredQuery.class));
  }

  @Test
  void getUserByUuidShouldReturnOkWhenUserExists() throws Exception {
    final String traceId = "4bf92f3577b34da6a3ce929d0e0e4736";
    final CreateUser200ResponseDto getUserByUuidResponse = userResponseDtoJson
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
                .header(RestHeaderNames.TRACE_ID_HEADER, traceId)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(
            MockMvcResultMatchers.header().string(RestHeaderNames.TRACE_ID_HEADER, traceId))
        .andExpect(MockMvcResultMatchers.content()
            .json(userResponseDtoJson.write(getUserByUuidResponse).getJson()));

    Mockito.verify(userControllerImpl).getUserByUuid(user.userId(), traceId);
    Mockito.verify(userRequestDtoMapper).toFindUserByUserIdQuery(user.userId());
    Mockito.verify(findUserByUserIdUseCaseImpl).query(Mockito.any(FindUserByUserIdQuery.class));
    Mockito.verify(userResponseDtoMapper).toUserReadDto(user);
    Mockito.verify(clock).instant();
  }

  @Test
  void deleteUserByUuidShouldReturnOkWhenUserExists() throws Exception {
    final CreateUser200ResponseDto deleteUserByUuidResponse = userResponseDtoJson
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

    Mockito.verify(userControllerImpl).deleteUserByUuid(user.getId(), null);
    Mockito.verify(userRequestDtoMapper).toDeleteUserCommand(user.getId());
    Mockito.verify(deleteUserUseCaseImpl).execute(Mockito.any(DeleteUserCommand.class));
    Mockito.verify(userResponseDtoMapper).toUserReadDto(user);
    Mockito.verify(clock).instant();
  }

  @Test
  void updateUserByUuidShouldReturnOkWhenRequestIsValid() throws Exception {
    final CreateUserRequestDto updateUserByUuidRequest = userUpdateDtoJson
        .readObject(userRequestResource.updateUserByUuid);
    final CreateUser200ResponseDto updateUserByUuidResponse = userResponseDtoJson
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

    Mockito.verify(userControllerImpl).updateUserByUuid(user.getId(), updateUserByUuidRequest, null);
    Mockito.verify(userRequestDtoMapper)
        .toUpdateUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(updateUserUseCaseImpl).execute(Mockito.any(UpdateUserCommand.class));
    Mockito.verify(userResponseDtoMapper).toUserReadDto(user);
    Mockito.verify(clock).instant();
  }

  @Test
  void patchUserByUuidShouldReturnOkWhenRequestIsValid() throws Exception {
    final PatchUserByUuidRequestDto patchUserByUuidRequest = userPatchDtoJson
        .readObject(userRequestResource.patchUserByUuid);
    final CreateUser200ResponseDto patchUserByUuidResponse = userResponseDtoJson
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
                .content(userRequestResource.patchUserByUuid.getContentAsString(StandardCharsets.UTF_8)))
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(MockMvcResultMatchers.content()
            .json(userResponseDtoJson.write(patchUserByUuidResponse).getJson()));

    Mockito.verify(userControllerImpl)
        .patchUserByUuid(user.getId(), patchUserByUuidRequest, null, null);
    Mockito.verify(userControllerAdapterImpl)
        .patchUserByUuid(
            user.getId(), patchUserByUuidRequest, null);
    Mockito.verify(userRequestDtoMapper)
        .toPatchUserCommand(ArgumentMatchers.eq(user.getId()), Mockito.any());
    Mockito.verify(patchUserUseCaseImpl).execute(Mockito.any(PatchUserCommand.class));
    Mockito.verify(userResponseDtoMapper).toUserReadDto(user);
    Mockito.verify(clock).instant();
  }

  @Test
  void patchUserByUuidShouldCaptureRequestWhenIdempotencyKeyIsProvided() throws Exception {
    final UUID idempotencyKey = UUID.fromString("00000000-0000-0000-0000-000000000062");
    final PatchUserByUuidRequestDto patchUserByUuidRequest =
        userPatchDtoJson.readObject(userRequestResource.patchUserByUuid);
    final CreateUser200ResponseDto patchUserByUuidResponse =
        userResponseDtoJson.readObject(userResponseResource.patchUserByUuid);
    final UUID userUuid = UUID.fromString("00000000-0000-0000-0000-000000000063");

    Mockito.when(patchUserIdempotentUseCase.execute(Mockito.any()))
        .thenReturn(Optional.of(patchUserByUuidResponse));

    mockMvc
        .perform(
            MockMvcRequestBuilders.patch("/users/{userUuid}", userUuid)
                .header("Idempotency-Key", idempotencyKey)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(userRequestResource.patchUserByUuid.getContentAsString(StandardCharsets.UTF_8)))
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(
            MockMvcResultMatchers.content()
                .json(userResponseDtoJson.write(patchUserByUuidResponse).getJson()));

    Mockito.verify(userControllerImpl)
        .patchUserByUuid(userUuid, patchUserByUuidRequest, idempotencyKey, null);
    Mockito.verify(userControllerAdapterImpl)
        .patchUserByUuid(
            userUuid, patchUserByUuidRequest, idempotencyKey);
    Mockito.verify(patchUserIdempotentUseCase)
        .execute(
            Mockito.argThat(
                command ->
                    command.requestSnapshot().idempotencyId().equals(idempotencyKey)
                        && command.resultType().equals(CreateUser200ResponseDto.class)
                        && command.requestSnapshot().method().equals("PATCH")
                        && command.requestSnapshot().path().equals("/users/" + userUuid)
                        && command
                            .requestSnapshot()
                            .body()
                            .equals(patchUserByUuidRequest)
                        && command.action() != null));
  }

  @Test
  void patchUserByUuidShouldTreatExplicitNullDescriptionAsPresent() throws Exception {
    final User user = UserTestDataBuilder.builder().build().user();
    final CreateUser200ResponseDto response =
        userResponseDtoJson.readObject(userResponseResource.patchUserByUuid);

    Mockito.when(clock.instant()).thenReturn(TestTime.FIXED_INSTANT);
    Mockito.when(patchUserUseCaseImpl.execute(Mockito.any(PatchUserCommand.class)))
        .thenReturn(user);

    mockMvc
        .perform(
            MockMvcRequestBuilders.patch("/users/{userUuid}", user.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content("{\"description\":null}"))
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(
            MockMvcResultMatchers.content().json(userResponseDtoJson.write(response).getJson()));

    Mockito.verify(patchUserUseCaseImpl)
        .execute(
            Mockito.argThat(
                command ->
                    command.description().present() && command.description().value() == null));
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
    Mockito.when(
        findUserByUserIdUseCaseImpl.query(Mockito.any(FindUserByUserIdQuery.class)))
        .thenThrow(new ResourceNotFoundException(
            ExceptionMessage.NOT_FOUND_DATA_MESSAGE + user.getId(), FailureType.NON_RETRYABLE));

    mockMvc.perform(
            MockMvcRequestBuilders.get("/users/{userUuid}", user.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(MockMvcResultMatchers.status().isNotFound())
        .andExpect(MockMvcResultMatchers.content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(
            MockMvcResultMatchers.jsonPath("$.type")
                .value(RestProblemDetailTypes.ABOUT_BLANK.toString()))
        .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("Not Found"))
        .andExpect(MockMvcResultMatchers.jsonPath("$.status").value(404))
        .andExpect(MockMvcResultMatchers.jsonPath("$.detail").value(ExceptionMessage.NOT_FOUND_DATA_MESSAGE + user.getId()))
        .andExpect(MockMvcResultMatchers.jsonPath("$.instance").value("/users/" + user.getId()))
        .andExpect(MockMvcResultMatchers.jsonPath("$.date").doesNotExist());

    Mockito.verify(userControllerImpl).getUserByUuid(user.getId(), null);
    Mockito.verify(findUserByUserIdUseCaseImpl).query(Mockito.any(FindUserByUserIdQuery.class));
  }

  @Test
  void getUserByUuidShouldReturnProblemDetailWhenUuidIsInvalid() throws Exception {
    mockMvc.perform(
            MockMvcRequestBuilders.get("/users/{userUuid}", "invalid")
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(MockMvcResultMatchers.status().isBadRequest())
        .andExpect(MockMvcResultMatchers.content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(
            MockMvcResultMatchers.jsonPath("$.type")
                .value(RestProblemDetailTypes.ABOUT_BLANK.toString()))
        .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("Bad Request"))
        .andExpect(MockMvcResultMatchers.jsonPath("$.status").value(400))
        .andExpect(MockMvcResultMatchers.jsonPath("$.detail").isString())
        .andExpect(MockMvcResultMatchers.jsonPath("$.instance").value("/users/invalid"));
  }

  @Test
  void getUserByUuidShouldNotEchoTraceIdWhenUuidIsInvalid() throws Exception {
    final String traceId = "4bf92f3577b34da6a3ce929d0e0e4736";
    mockMvc.perform(
            MockMvcRequestBuilders.get("/users/{userUuid}", "invalid")
                .header(RestHeaderNames.TRACE_ID_HEADER, traceId)
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(MockMvcResultMatchers.status().isBadRequest())
        .andExpect(
            MockMvcResultMatchers.header().string(RestHeaderNames.TRACE_ID_HEADER, ""))
        .andExpect(MockMvcResultMatchers.jsonPath("$.traceId").doesNotExist());
  }

  @Test
  void getUserByUuidShouldReturnEmptyTraceIdWhenUuidIsInvalid() throws Exception {
    mockMvc.perform(
            MockMvcRequestBuilders.get("/users/{userUuid}", "invalid")
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(MockMvcResultMatchers.status().isBadRequest())
        .andExpect(
            MockMvcResultMatchers.header().string(RestHeaderNames.TRACE_ID_HEADER, ""))
        .andExpect(MockMvcResultMatchers.jsonPath("$.traceId").doesNotExist());
  }

  @Test
  void deleteUserByUuidShouldReturn404WhenUserNotFound() throws Exception {
    final User user = UserTestDataBuilder.builder().build().user();
    Mockito.when(
        deleteUserUseCaseImpl.execute(Mockito.any(DeleteUserCommand.class)))
        .thenThrow(new ResourceNotFoundException(
            ExceptionMessage.NOT_FOUND_DATA_MESSAGE + user.getId(), FailureType.NON_RETRYABLE));

    mockMvc.perform(
            MockMvcRequestBuilders.delete("/users/{userUuid}", user.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(MockMvcResultMatchers.status().isNotFound())
        .andExpect(MockMvcResultMatchers.content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(MockMvcResultMatchers.jsonPath("$.status").value(404))
        .andExpect(MockMvcResultMatchers.jsonPath("$.detail").value(ExceptionMessage.NOT_FOUND_DATA_MESSAGE + user.getId()));

    Mockito.verify(userControllerImpl).deleteUserByUuid(user.getId(), null);
    Mockito.verify(deleteUserUseCaseImpl).execute(Mockito.any(DeleteUserCommand.class));
  }

  @Test
  void createUserShouldReturn400WhenEmailIsInvalid() throws Exception {
    final UUID idempotencyKey = UUID.fromString("00000000-0000-0000-0000-000000000064");
    final CreateUserRequestDto createUserRequest = userCreateDtoJson
        .readObject(userRequestResource.createUser);
    Mockito.when(createUserIdempotentUseCase.execute(Mockito.any()))
        .thenThrow(new IllegalArgumentException(ExceptionMessage.INVALID_EMAIL_FORMAT));

    mockMvc.perform(
            MockMvcRequestBuilders.post("/users")
                .header("Idempotency-Key", idempotencyKey)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(userCreateDtoJson.write(createUserRequest).getJson()))
        .andExpect(MockMvcResultMatchers.status().isBadRequest())
        .andExpect(MockMvcResultMatchers.content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(MockMvcResultMatchers.jsonPath("$.status").value(400))
        .andExpect(MockMvcResultMatchers.jsonPath("$.detail").value(ExceptionMessage.INVALID_EMAIL_FORMAT));

    Mockito.verify(userControllerImpl)
        .createUser(
            Mockito.any(CreateUserRequestDto.class),
            Mockito.eq(idempotencyKey),
            Mockito.isNull());
    Mockito.verify(createUserIdempotentUseCase).execute(Mockito.any());
  }

  @Test
  void createUserShouldReturn422WhenIdempotencyBodyDiffers() throws Exception {
    final CreateUserRequestDto request =
        userCreateDtoJson.readObject(userRequestResource.createUser);
    Mockito.when(createUserIdempotentUseCase.execute(Mockito.any()))
        .thenThrow(new IdempotencyRequestMismatchException("Different request body"));

    mockMvc.perform(
            MockMvcRequestBuilders.post("/users")
                .header("Idempotency-Key", UUID.fromString("00000000-0000-0000-0000-000000000065"))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(userCreateDtoJson.write(request).getJson()))
        .andExpect(MockMvcResultMatchers.status().isUnprocessableEntity())
        .andExpect(MockMvcResultMatchers.content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(MockMvcResultMatchers.jsonPath("$.status").value(422))
        .andExpect(MockMvcResultMatchers.jsonPath("$.detail").value("Different request body"));
    Mockito.verifyNoInteractions(createUserUseCaseImpl);
  }

}
