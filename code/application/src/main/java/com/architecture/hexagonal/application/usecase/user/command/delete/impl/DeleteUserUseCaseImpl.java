package com.architecture.hexagonal.application.usecase.user.command.delete.impl;

import com.architecture.hexagonal.application.model.command.user.DeleteUserCommand;
import com.architecture.hexagonal.application.port.in.command.CommandBus;
import com.architecture.hexagonal.application.service.user.impl.UserServiceImpl;
import com.architecture.hexagonal.domain.annotation.ApplicationUseCase;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionWriteBoundary;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@ApplicationUseCase
public class DeleteUserUseCaseImpl implements CommandBus<DeleteUserCommand, User> {

  private final TransactionWriteBoundary transactionWriteBoundary;
  private final UserServiceImpl userServiceImpl;

  @Override
  public User execute(final @NonNull DeleteUserCommand deleteUserCommand) {
    return transactionWriteBoundary.execute(
        () -> userServiceImpl.deleteUser(deleteUserCommand.userId()));
  }
}
