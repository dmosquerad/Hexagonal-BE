package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.integration.controller.email.impl;

import com.architecture.hexagonal.domain.databuilder.model.vo.time.TestTime;
import com.architecture.hexagonal.domain.databuilder.model.vo.email.EmailBlockRulesVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.email.EmailBlockRulesVo;
import com.architecture.hexagonal.application.usecase.email.query.getblockedrules.impl.GetBlockedRulesUseCaseImpl;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.email.server.dto.GetBlockedRules200ResponseDto;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.config.TestApplication;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.constant.RestHeaderNames;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.constant.RestProblemDetailTypes;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.config.RestClockConfig.RestBeanNaming;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.controller.email.impl.EmailControllerImpl;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.adapter.mail.impl.EmailControllerAdapterImpl;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.exception.RestApiException;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.integration.resources.email.EmailResponseResource;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.email.GetBlockedRulesResponseDtoMapper;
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
import org.springframework.http.HttpStatus;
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
@Import({EmailResponseResource.class, EmailControllerAdapterImpl.class})
class EmailControllerImplTestIT {

  @Autowired
  MockMvc mockMvc;

  @Autowired
  JacksonTester<GetBlockedRules200ResponseDto> getBlockedRules200ResponseDtoJson;

  @Autowired
  EmailResponseResource emailResponseResource;

  @MockitoSpyBean
  EmailControllerImpl emailControllerImpl;

  @MockitoSpyBean
  EmailControllerAdapterImpl emailControllerAdapterImpl;

  @MockitoBean
  GetBlockedRulesUseCaseImpl getBlockedRulesUseCaseImpl;

  @MockitoSpyBean
  GetBlockedRulesResponseDtoMapper getBlockedRulesResponseDtoMapper;

  @MockitoSpyBean
  @Qualifier(RestBeanNaming.REST_CLOCK)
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

    final GetBlockedRules200ResponseDto expectedResponse = getBlockedRules200ResponseDtoJson
        .readObject(emailResponseResource.getBlockedRules);

    Mockito.when(clock.instant()).thenReturn(TestTime.FIXED_INSTANT);
    Mockito.when(getBlockedRulesUseCaseImpl.query()).thenReturn(emailBlockRulesVo);

    mockMvc.perform(
            MockMvcRequestBuilders.get("/emails/blocks")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(MockMvcResultMatchers.content()
                .json(getBlockedRules200ResponseDtoJson.write(expectedResponse).getJson()));

    Mockito.verify(emailControllerImpl).getBlockedRules(null);
    Mockito.verify(getBlockedRulesUseCaseImpl).query();
    Mockito.verify(getBlockedRulesResponseDtoMapper).toGetBlockedRulesDataDto(emailBlockRulesVo);
    Mockito.verify(clock).instant();
  }

  @Test
  void getBlockedRulesShouldUseRestApiExceptionStatusAndDetail() throws Exception {
    Mockito.when(getBlockedRulesUseCaseImpl.query())
        .thenThrow(new RestApiException(HttpStatus.BAD_GATEWAY, "Upstream unavailable"));

    mockMvc.perform(
            MockMvcRequestBuilders.get("/emails/blocks")
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(MockMvcResultMatchers.status().isBadGateway())
        .andExpect(MockMvcResultMatchers.content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(MockMvcResultMatchers.jsonPath("$.status").value(502))
        .andExpect(MockMvcResultMatchers.jsonPath("$.detail").value("Upstream unavailable"))
        .andExpect(MockMvcResultMatchers.jsonPath("$.instance").value("/emails/blocks"));
  }

  @Test
  void getBlockedRulesShouldReturnProblemDetailWhenProcessingFails() throws Exception {
    Mockito.when(getBlockedRulesUseCaseImpl.query())
        .thenThrow(new IllegalStateException("failure"));

    mockMvc.perform(
            MockMvcRequestBuilders.get("/emails/blocks")
                .header(RestHeaderNames.TRACE_ID_HEADER, "4bf92f3577b34da6a3ce929d0e0e4736")
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(MockMvcResultMatchers.status().isInternalServerError())
        .andExpect(MockMvcResultMatchers.header()
            .string(RestHeaderNames.TRACE_ID_HEADER, ""))
        .andExpect(MockMvcResultMatchers.content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(
            MockMvcResultMatchers.jsonPath("$.type")
                .value(RestProblemDetailTypes.ABOUT_BLANK.toString()))
        .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("Internal Server Error"))
        .andExpect(MockMvcResultMatchers.jsonPath("$.status").value(500))
        .andExpect(MockMvcResultMatchers.jsonPath("$.detail").value("failure"))
        .andExpect(MockMvcResultMatchers.jsonPath("$.instance").value("/emails/blocks"))
        .andExpect(MockMvcResultMatchers.jsonPath("$.traceId").doesNotExist())
        .andExpect(MockMvcResultMatchers.jsonPath("$.date").doesNotExist());
  }
}
