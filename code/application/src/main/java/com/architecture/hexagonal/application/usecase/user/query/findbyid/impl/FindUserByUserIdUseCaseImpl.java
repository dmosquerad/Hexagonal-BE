package com.architecture.hexagonal.application.usecase.user.query.findbyid.impl;

import com.architecture.hexagonal.application.model.query.user.FindUserByUserIdQuery;
import com.architecture.hexagonal.application.service.user.UserService;
import com.architecture.hexagonal.application.usecase.user.query.findbyid.FindUserByUserIdUseCase;
import com.architecture.hexagonal.domain.annotation.ApplicationUseCase;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionReadBoundary;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@ApplicationUseCase
public class FindUserByUserIdUseCaseImpl implements FindUserByUserIdUseCase {

  private final TransactionReadBoundary transactionReadBoundary;
  private final UserService userService;

  @Override
  public User query(final @NonNull FindUserByUserIdQuery findUserByUserIdQuery) {
    return transactionReadBoundary.execute(
        () -> userService.findUserById(findUserByUserIdQuery.userId()));
  }

}
