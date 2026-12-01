package com.architecture.hexagonal.application.usecase.user.query.exists.impl;

import com.architecture.hexagonal.application.model.query.user.UserExistsQuery;
import com.architecture.hexagonal.application.port.in.transaction.TransactionReadBoundary;
import com.architecture.hexagonal.application.service.user.UserService;
import com.architecture.hexagonal.application.usecase.user.query.exists.UserExistsUseCase;
import com.architecture.hexagonal.domain.annotation.ApplicationUseCase;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@ApplicationUseCase
public class UserExistsUseCaseImpl implements UserExistsUseCase {

  private final TransactionReadBoundary transactionReadBoundary;
  private final UserService userService;

  @Override
  public Void handle(final @NonNull UserExistsQuery userExistsQuery) {
    return transactionReadBoundary.execute(
        () -> {
          userService.existsUser(userExistsQuery.userId());
          return null;
        });
  }
}
