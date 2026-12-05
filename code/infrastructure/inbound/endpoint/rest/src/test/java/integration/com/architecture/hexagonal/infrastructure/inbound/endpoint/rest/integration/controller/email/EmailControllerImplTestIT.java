package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.integration.controller.email;

import com.architecture.hexagonal.domain.databuilder.model.vo.time.TestTime;
import com.architecture.hexagonal.domain.databuilder.model.vo.email.EmailBlockRulesVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.email.EmailBlockRulesVo;
import com.architecture.hexagonal.application.usecase.email.query.getblockedrules.GetBlockedRulesUseCase;
import com.architecture.hexagonal.application.usecase.user.command.create.CreateUserUseCase;
import com.architecture.hexagonal.application.usecase.user.command.delete.DeleteUserUseCase;
import com.architecture.hexagonal.application.usecase.user.command.patch.PatchUserUseCase;
import com.architecture.hexagonal.application.usecase.user.command.update.UpdateUserUseCase;
import com.architecture.hexagonal.application.usecase.user.query.exists.UserExistsUseCase;
import com.architecture.hexagonal.application.usecase.user.query.findbyid.FindUserByUserIdUseCase;
import com.architecture.hexagonal.application.usecase.user.query.getall.GetAllUsersUseCase;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.email.server.dto.EmailBlockRulesResponseDto;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.config.TestApplication;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.config.RestClockConfig;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.controller.email.EmailControllerImpl;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.adapter.mail.EmailControllerAdapterImpl;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.integration.resources.email.EmailResponseResource;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.email.EmailBlockRulesDtoMapper;
import java.time.Clock;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.autoconfigure.json.AutoConfigureJsonTesters;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@SpringBootTest(classes = EmailControllerImpl.class)
@AutoConfigureMockMvc
@AutoConfigureJsonTesters
@ContextConfiguration(classes = TestApplication.class)
@Import(EmailResponseResource.class)
class EmailControllerImplTestIT {

  @Autowired
  MockMvc mockMvc;

  @Autowired
  JacksonTester<EmailBlockRulesResponseDto> emailBlockRulesResponseDtoJson;

  @Autowired
  EmailResponseResource emailResponseResource;

  @MockitoSpyBean
  EmailControllerImpl emailControllerImpl;

  @MockitoSpyBean
  EmailControllerAdapterImpl emailControllerAdapter;

  @MockitoBean
  GetBlockedRulesUseCase getBlockedRulesUseCase;

  @MockitoBean CreateUserUseCase createUserUseCase;
  @MockitoBean DeleteUserUseCase deleteUserUseCase;
  @MockitoBean UpdateUserUseCase updateUserUseCase;
  @MockitoBean PatchUserUseCase patchUserUseCase;
  @MockitoBean FindUserByUserIdUseCase findUserByUserIdUseCase;
  @MockitoBean UserExistsUseCase userExistsUseCase;
  @MockitoBean GetAllUsersUseCase getAllUsersUseCase;

  @MockitoSpyBean
  EmailBlockRulesDtoMapper emailBlockRulesDtoMapper;

  @MockitoSpyBean
  @Qualifier(RestClockConfig.REST_CLOCK)
  Clock clock;

  @Test
  void getBlockedRulesShouldReturnBlockedRulesResponseWhenBlockedRulesExist() throws Exception {

    final EmailBlockRulesVo emailBlockRulesVo =
        EmailBlockRulesVoTestDataBuilder.builder()
            .email(Set.of("test@example.com"))
            .host(Set.of("example"))
            .tld(Set.of("com"))
            .domain(Set.of("example.com"))
            .username(Set.of("test"))
            .build()
            .emailBlockRulesVo();

    final EmailBlockRulesResponseDto expectedResponse = emailBlockRulesResponseDtoJson
        .readObject(emailResponseResource.getBlockedRules);

    Mockito.when(clock.instant()).thenReturn(TestTime.FIXED_INSTANT);
    Mockito.when(getBlockedRulesUseCase.query()).thenReturn(emailBlockRulesVo);

    mockMvc.perform(
            MockMvcRequestBuilders.get("/emails/blocks")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(MockMvcResultMatchers.content()
                .json(emailBlockRulesResponseDtoJson.write(expectedResponse).getJson()));

    Mockito.verify(emailControllerImpl).getBlockedRules();
    Mockito.verify(getBlockedRulesUseCase).query();
    Mockito.verify(emailBlockRulesDtoMapper).toEmailBlockRulesDto(emailBlockRulesVo);
    Mockito.verify(clock).instant();
  }
}
