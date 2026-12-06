package com.architecture.hexagonal.application.integration.usecase.user.query.getall.impl;

import com.architecture.hexagonal.application.databuilder.model.query.user.GetUsersInputTestDataBuilder;
import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionReadBoundary;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GetAllUsersUseCaseImplTestIT {

  @Mock private UserRepositoryReadPort userRepositoryReadPort;
  @Mock private UserRepositoryWritePort userRepositoryWritePort;
  @Mock private EventPublisher<UserCreatedEvent> userCreatedEventPublisher;
  @Mock private EventPublisher<UserDeletedEvent> userDeletedEventPublisher;
  @Mock private EventPublisher<UserUpdatedEvent> userUpdatedEventPublisher;
  @Mock private EmailConfigurationPort emailConfigurationPort;

  @Spy private SpyTransactionReadBoundary transactionReadBoundary =
      new SpyTransactionReadBoundary();

  private GetAllUsersUseCaseImpl getAllUsersUseCaseImpl;

  @BeforeEach
  void setUp() {
    final EmailServiceImpl emailServiceImpl = new EmailServiceImpl(emailConfigurationPort);
    final UserServiceImpl userServiceImpl =
        new UserServiceImpl(
            userRepositoryReadPort,
            userRepositoryWritePort,
            userCreatedEventPublisher,
            userDeletedEventPublisher,
            userUpdatedEventPublisher);

    getAllUsersUseCaseImpl =
        new GetAllUsersUseCaseImpl(
            transactionReadBoundary, emailServiceImpl, userServiceImpl);
  }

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
  }
}
