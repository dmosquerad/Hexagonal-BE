package com.architecture.hexagonal.application.usecase.user.query.getall.impl;

import com.architecture.hexagonal.application.databuilder.model.query.user.GetUsersInputTestDataBuilder;
import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionReadBoundary;
import com.architecture.hexagonal.application.mapper.pagination.PaginationVoMapper;
import com.architecture.hexagonal.application.model.query.user.GetUsersFilteredQuery;
import com.architecture.hexagonal.application.service.email.impl.EmailServiceImpl;
import com.architecture.hexagonal.application.service.user.impl.UserServiceImpl;
import com.architecture.hexagonal.domain.databuilder.model.criteria.user.UserEmailCriteriaTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.email.EmailBlockRulesVoTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.pagination.PaginationResultVoTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.pagination.PaginationVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.criteria.user.UserEmailCriteria;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.model.vo.email.EmailBlockRulesVo;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationResultVo;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationVo;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionReadBoundary;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GetAllUsersUseCaseImplTest {

  @Mock private UserServiceImpl userServiceImpl;

  @Mock private EmailServiceImpl emailServiceImpl;

  @Spy private TransactionReadBoundary transactionBoundary = new SpyTransactionReadBoundary();
  @Spy private PaginationVoMapper paginationVoMapper = Mappers.getMapper(PaginationVoMapper.class);

  private GetAllUsersUseCaseImpl getAllUsersUseCaseImpl;

  @BeforeEach
  void setUp() {
    getAllUsersUseCaseImpl =
        new GetAllUsersUseCaseImpl(
            transactionBoundary, emailServiceImpl, userServiceImpl, paginationVoMapper);
  }

  @Test
  void applyShouldNotFetchBlockedRulesWhenBlockEmailIsNull() {
    final GetUsersFilteredQuery query =
        GetUsersInputTestDataBuilder.builder().build().getUsersInput();
    final UserEmailCriteria criteria =
        UserEmailCriteriaTestDataBuilder.builder()
            .blockEmail(null)
            .blockedRules(null)
            .build()
            .userEmailCriteria();
    final PaginationVo paginationVo =
        PaginationVoTestDataBuilder.builder()
            .page(query.pagination().page())
            .size(query.pagination().size())
            .build()
            .paginationVo();
    final PaginationResultVo<User> expectedResult =
        PaginationResultVoTestDataBuilder.<User>builder().build().paginationResult();
    Mockito.when(userServiceImpl.getAllUsers(criteria, paginationVo)).thenReturn(expectedResult);

    final PaginationResultVo<User> result = getAllUsersUseCaseImpl.query(query);

    AssertionsForClassTypes.assertThat(result).isSameAs(expectedResult);
    Mockito.verify(paginationVoMapper).toPaginationVo(query.pagination());
    Mockito.verify(emailServiceImpl, Mockito.never()).getBlockedRules();
    Mockito.verify(userServiceImpl).getAllUsers(criteria, paginationVo);
    Mockito.verify(transactionBoundary).execute(Mockito.any());
  }

  @Test
  void applyShouldUseUnpaginatedServiceOverloadWhenPaginationIsNotProvided() {
    final GetUsersFilteredQuery query =
        GetUsersInputTestDataBuilder.builder().pagination(null).build().getUsersInput();
    final UserEmailCriteria criteria =
        UserEmailCriteriaTestDataBuilder.builder()
            .blockEmail(null)
            .blockedRules(null)
            .build()
            .userEmailCriteria();
    final PaginationResultVo<User> expectedResult =
        PaginationResultVoTestDataBuilder.<User>builder().build().paginationResult();
    Mockito.when(userServiceImpl.getAllUsers(criteria)).thenReturn(expectedResult);

    final PaginationResultVo<User> result = getAllUsersUseCaseImpl.query(query);

    AssertionsForClassTypes.assertThat(result).isSameAs(expectedResult);
    Mockito.verifyNoInteractions(paginationVoMapper);
    Mockito.verify(userServiceImpl).getAllUsers(criteria);
    Mockito.verify(transactionBoundary).execute(Mockito.any());
  }

  @Test
  void applyShouldFetchBlockedRulesWhenBlockEmailIsProvided() {
    final GetUsersFilteredQuery query =
        GetUsersInputTestDataBuilder.builder().blockEmail(true).build().getUsersInput();
    final EmailBlockRulesVo blockedRules =
        EmailBlockRulesVoTestDataBuilder.builder().build().emailBlockRulesVo();
    final UserEmailCriteria criteria =
        UserEmailCriteriaTestDataBuilder.builder()
            .blockEmail(query.blockEmail())
            .build()
            .userEmailCriteria();
    final PaginationVo paginationVo =
        PaginationVoTestDataBuilder.builder()
            .page(query.pagination().page())
            .size(query.pagination().size())
            .build()
            .paginationVo();
    final PaginationResultVo<User> expectedResult =
        PaginationResultVoTestDataBuilder.<User>builder().build().paginationResult();
    Mockito.when(emailServiceImpl.getBlockedRules()).thenReturn(blockedRules);
    Mockito.when(userServiceImpl.getAllUsers(criteria, paginationVo)).thenReturn(expectedResult);

    final PaginationResultVo<User> result = getAllUsersUseCaseImpl.query(query);

    AssertionsForClassTypes.assertThat(result).isSameAs(expectedResult);
    Mockito.verify(paginationVoMapper).toPaginationVo(query.pagination());
    Mockito.verify(emailServiceImpl).getBlockedRules();
    Mockito.verify(userServiceImpl).getAllUsers(criteria, paginationVo);
    Mockito.verify(transactionBoundary, Mockito.times(2)).execute(Mockito.any());
  }

  @Test
  void applyShouldPreserveFalseWhenBlockEmailIsFalse() {
    final GetUsersFilteredQuery query =
        GetUsersInputTestDataBuilder.builder().blockEmail(false).build().getUsersInput();
    final EmailBlockRulesVo blockedRules =
        EmailBlockRulesVoTestDataBuilder.builder().build().emailBlockRulesVo();
    final UserEmailCriteria criteria =
        UserEmailCriteriaTestDataBuilder.builder()
            .blockEmail(query.blockEmail())
            .build()
            .userEmailCriteria();
    final PaginationVo paginationVo =
        PaginationVoTestDataBuilder.builder()
            .page(query.pagination().page())
            .size(query.pagination().size())
            .build()
            .paginationVo();
    final PaginationResultVo<User> expectedResult =
        PaginationResultVoTestDataBuilder.<User>builder().build().paginationResult();
    Mockito.when(emailServiceImpl.getBlockedRules()).thenReturn(blockedRules);
    Mockito.when(userServiceImpl.getAllUsers(criteria, paginationVo)).thenReturn(expectedResult);

    final PaginationResultVo<User> result = getAllUsersUseCaseImpl.query(query);

    AssertionsForClassTypes.assertThat(result).isSameAs(expectedResult);
    Mockito.verify(paginationVoMapper).toPaginationVo(query.pagination());
    Mockito.verify(emailServiceImpl).getBlockedRules();
    Mockito.verify(userServiceImpl).getAllUsers(criteria, paginationVo);
    Mockito.verify(transactionBoundary, Mockito.times(2)).execute(Mockito.any());
  }
}
