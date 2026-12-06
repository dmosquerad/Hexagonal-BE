package com.architecture.hexagonal.application.usecase.user.query.exists.impl;

import com.architecture.hexagonal.application.model.query.user.UserExistsQuery;
import com.architecture.hexagonal.application.port.in.query.QueryBus;
import com.architecture.hexagonal.application.service.user.impl.UserServiceImpl;
import com.architecture.hexagonal.domain.annotation.ApplicationUseCase;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionReadBoundary;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@ApplicationUseCase
public class UserExistsUseCaseImpl implements QueryBus<UserExistsQuery, Void> {

  private final TransactionReadBoundary transactionReadBoundary;
  private final UserServiceImpl userServiceImpl;

  @Override
  public Void query(final @NonNull UserExistsQuery userExistsQuery) {
    return transactionReadBoundary.execute(
        () -> {
          userServiceImpl.existsUser(userExistsQuery.userId());
          return null;
        });
  }
}
