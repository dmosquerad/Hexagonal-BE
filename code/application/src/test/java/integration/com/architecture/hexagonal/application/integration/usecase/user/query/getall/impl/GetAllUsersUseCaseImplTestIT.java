package com.architecture.hexagonal.application.integration.usecase.user.query.getall.impl;

import com.architecture.hexagonal.application.databuilder.model.query.user.GetUsersInputTestDataBuilder;
import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionReadBoundary;
import com.architecture.hexagonal.application.mapper.pagination.PaginationVoMapperImpl;
import com.architecture.hexagonal.application.mapper.pagination.PaginationVoMapper;
import com.architecture.hexagonal.application.mapper.user.UserEventMapperImpl;
import com.architecture.hexagonal.application.mapper.user.UserEventMapper;
import com.architecture.hexagonal.application.model.query.user.GetUsersFilteredQuery;
import com.architecture.hexagonal.application.service.email.impl.EmailServiceImpl;
import com.architecture.hexagonal.application.service.user.impl.UserServiceImpl;
import com.architecture.hexagonal.application.usecase.user.query.getall.impl.GetAllUsersUseCaseImpl;
import com.architecture.hexagonal.domain.databuilder.model.vo.email.EmailBlockRulesVoTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.pagination.PaginationResultVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.criteria.user.UserEmailCriteria;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.model.event.user.UserCreatedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserDeletedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserUpdatedEvent;
import com.architecture.hexagonal.domain.model.vo.email.EmailBlockRulesVo;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationResultVo;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationVo;
import com.architecture.hexagonal.domain.port.out.configuration.EmailConfigurationPort;
import com.architecture.hexagonal.domain.port.out.event.EventPublisher;
import com.architecture.hexagonal.domain.port.out.repository.user.UserRepositoryReadPort;
import com.architecture.hexagonal.domain.port.out.repository.user.UserRepositoryWritePort;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig(
    {GetAllUsersUseCaseImpl.class, EmailServiceImpl.class, UserServiceImpl.class,
      UserEventMapperImpl.class, PaginationVoMapperImpl.class, SpyTransactionReadBoundary.class})
class GetAllUsersUseCaseImplTestIT {

  @MockitoBean private UserRepositoryReadPort userRepositoryReadPort;
  @MockitoBean private UserRepositoryWritePort userRepositoryWritePort;
  @MockitoBean private EventPublisher<UserCreatedEvent> userCreatedEventPublisher;
  @MockitoBean private EventPublisher<UserDeletedEvent> userDeletedEventPublisher;
  @MockitoBean private EventPublisher<UserUpdatedEvent> userUpdatedEventPublisher;
  @MockitoBean private EmailConfigurationPort emailConfigurationPort;
  @MockitoSpyBean private SpyTransactionReadBoundary transactionReadBoundary;
  @MockitoSpyBean private PaginationVoMapper paginationVoMapper;
  @MockitoSpyBean private UserEventMapper userEventMapper;
  @Autowired private GetAllUsersUseCaseImpl getAllUsersUseCaseImpl;

  @Test
  void getUsersFilteredUseCaseShouldLoadRulesAndReturnUsersWhenBlockEmailIsProvided() {
    final GetUsersFilteredQuery query =
        GetUsersInputTestDataBuilder.builder()
            .blockEmail(true)
            .build()
            .getUsersInput();
    final EmailBlockRulesVo blockedRules =
        EmailBlockRulesVoTestDataBuilder.builder().build().emailBlockRulesVo();
    final UserEmailCriteria criteria =
        UserEmailCriteria.builder()
            .host(query.host())
            .blockEmail(query.blockEmail())
            .blockedRules(blockedRules)
            .build();
    final PaginationVo pagination =
        PaginationVo.builder()
            .page(query.pagination().page())
            .size(query.pagination().size())
            .build();
    final PaginationResultVo<User> expectedResult =
        PaginationResultVoTestDataBuilder.<User>builder()
            .page(1)
            .size(10)
            .totalElements(0L)
            .totalPages(0)
            .build()
            .paginationResult();

    Mockito.when(emailConfigurationPort.getBlockedRules()).thenReturn(blockedRules);
    Mockito.when(userRepositoryReadPort.getAllUsers(criteria, pagination))
        .thenReturn(expectedResult);

    final PaginationResultVo<User> result = getAllUsersUseCaseImpl.query(query);

    Assertions.assertThat(result).isSameAs(expectedResult);
    Mockito.verify(transactionReadBoundary, Mockito.times(2))
        .execute(ArgumentMatchers.any());
    Mockito.verify(emailConfigurationPort).getBlockedRules();
    Mockito.verify(userRepositoryReadPort).getAllUsers(criteria, pagination);
    Mockito.verify(paginationVoMapper).toPaginationVo(query.pagination());
    Mockito.verifyNoInteractions(userEventMapper);
  }

  @Test
  void getUsersFilteredUseCaseShouldSkipRulesWhenBlockEmailIsNotProvided() {
    final GetUsersFilteredQuery query =
        GetUsersInputTestDataBuilder.builder()
            .pagination(null)
            .build()
            .getUsersInput();
    final UserEmailCriteria criteria =
        UserEmailCriteria.builder()
            .host(query.host())
            .blockEmail(query.blockEmail())
            .build();
    final PaginationResultVo<User> expectedResult =
        PaginationResultVoTestDataBuilder.<User>builder()
            .size(0)
            .totalElements(0L)
            .build()
            .paginationResult();

    Mockito.when(userRepositoryReadPort.getAllUsers(criteria)).thenReturn(expectedResult);

    final PaginationResultVo<User> result = getAllUsersUseCaseImpl.query(query);

    Assertions.assertThat(result).isSameAs(expectedResult);
    Mockito.verify(transactionReadBoundary).execute(ArgumentMatchers.any());
    Mockito.verify(emailConfigurationPort, Mockito.never()).getBlockedRules();
    Mockito.verify(userRepositoryReadPort).getAllUsers(criteria);
    Mockito.verifyNoInteractions(paginationVoMapper, userEventMapper);
  }
}
