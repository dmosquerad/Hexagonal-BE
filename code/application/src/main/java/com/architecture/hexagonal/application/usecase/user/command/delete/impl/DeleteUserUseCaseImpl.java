package com.architecture.hexagonal.application.usecase.user.command.delete.impl;

import com.architecture.hexagonal.application.model.command.user.DeleteUserCommand;
import com.architecture.hexagonal.application.port.in.transaction.TransactionWriteBoundary;
import com.architecture.hexagonal.application.service.user.UserService;
import com.architecture.hexagonal.application.usecase.user.command.delete.DeleteUserUseCase;
import com.architecture.hexagonal.domain.annotation.ApplicationUseCase;
import com.architecture.hexagonal.domain.model.entity.user.User;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@ApplicationUseCase
public class DeleteUserUseCaseImpl implements DeleteUserUseCase {

  private final TransactionWriteBoundary transactionWriteBoundary;
  private final UserService userService;

  @Override
  public User handle(final @NonNull DeleteUserCommand deleteUserCommand) {
    return transactionWriteBoundary.execute(
        () -> userService.deleteUser(deleteUserCommand.userId()));
  }
}
