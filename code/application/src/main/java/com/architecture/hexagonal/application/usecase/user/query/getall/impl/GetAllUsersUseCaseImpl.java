package com.architecture.hexagonal.application.usecase.user.query.getall.impl;

import com.architecture.hexagonal.application.mapper.pagination.PaginationVoMapper;
import com.architecture.hexagonal.application.model.query.user.GetUsersFilteredQuery;
import com.architecture.hexagonal.application.model.vo.pagination.Pagination;
import com.architecture.hexagonal.application.port.in.query.QueryBus;
import com.architecture.hexagonal.application.service.email.impl.EmailServiceImpl;
import com.architecture.hexagonal.application.service.user.impl.UserServiceImpl;
import com.architecture.hexagonal.domain.model.criteria.user.UserEmailCriteria;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.model.vo.email.EmailBlockRulesVo;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationResultVo;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationVo;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionReadBoundary;
import java.util.Objects;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class GetAllUsersUseCaseImpl
    implements QueryBus<GetUsersFilteredQuery, PaginationResultVo<User>> {

  private final TransactionReadBoundary transactionReadBoundary;
  private final EmailServiceImpl emailServiceImpl;
  private final UserServiceImpl userServiceImpl;
  private final PaginationVoMapper paginationVoMapper;

  @Override
  public PaginationResultVo<User> query(
      final @NonNull GetUsersFilteredQuery getUsersFilteredQuery) {
    final Boolean blockEmail = getUsersFilteredQuery.blockEmail();
    final Pagination contractPagination = getUsersFilteredQuery.pagination();
    final PaginationVo paginationVo =
        Objects.isNull(contractPagination)
            ? null
            : paginationVoMapper.toPaginationVo(contractPagination);
    final EmailBlockRulesVo blockedRules =
        Objects.nonNull(blockEmail)
            ? transactionReadBoundary.execute(emailServiceImpl::getBlockedRules)
            : null;
    final UserEmailCriteria criteria =
        UserEmailCriteria.builder()
            .host(getUsersFilteredQuery.host())
            .blockEmail(blockEmail)
            .blockedRules(blockedRules)
            .build();

    return transactionReadBoundary.execute(
        () ->
            Objects.isNull(paginationVo)
                ? userServiceImpl.getAllUsers(criteria)
                : userServiceImpl.getAllUsers(criteria, paginationVo));
  }
}
