package com.architecture.hexagonal.application.usecase.user.command.update.impl;

import com.architecture.hexagonal.application.model.command.user.UpdateUserCommand;
import com.architecture.hexagonal.application.port.in.command.CommandBus;
import com.architecture.hexagonal.application.service.email.impl.EmailServiceImpl;
import com.architecture.hexagonal.application.service.user.impl.UserServiceImpl;
import com.architecture.hexagonal.domain.annotation.ApplicationUseCase;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.exception.InvalidValueException;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.model.vo.email.factory.EmailVoFactory;
import com.architecture.hexagonal.domain.model.vo.exception.FailureType;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionWriteBoundary;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@ApplicationUseCase
public class UpdateUserUseCaseImpl implements CommandBus<UpdateUserCommand, User> {

  private final TransactionWriteBoundary transactionWriteBoundary;
  private final EmailServiceImpl emailServiceImpl;
  private final UserServiceImpl userServiceImpl;

  @Override
  public User execute(final @NonNull UpdateUserCommand updateUserCommand) {
    final User user =
        User.builder()
            .userId(updateUserCommand.userId())
            .name(updateUserCommand.name())
            .description(updateUserCommand.description())
            .email(EmailVoFactory.from(updateUserCommand.email()))
            .build();
    return transactionWriteBoundary.execute(
        () -> {
          if (emailServiceImpl.isEmailBlocked(user.email())) {
            throw new InvalidValueException(
                ExceptionMessage.EMAIL_NO_ALLOWED_MESSAGE + user.email().getEmail(),
                FailureType.NON_RETRYABLE);
          }
          return userServiceImpl.updateUser(user);
        });
  }
}
