package com.architecture.hexagonal.application.usecase.user.command.patch.impl;

import com.architecture.hexagonal.application.model.command.user.PatchUserCommand;
import com.architecture.hexagonal.application.port.in.command.CommandBus;
import com.architecture.hexagonal.application.service.email.impl.EmailServiceImpl;
import com.architecture.hexagonal.application.service.user.impl.UserServiceImpl;
import com.architecture.hexagonal.domain.annotation.ApplicationUseCase;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.exception.InvalidValueException;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.model.vo.email.EmailVo;
import com.architecture.hexagonal.domain.model.vo.email.factory.EmailVoFactory;
import com.architecture.hexagonal.domain.model.vo.exception.FailureType;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionWriteBoundary;
import java.util.Objects;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;

@RequiredArgsConstructor
@ApplicationUseCase
public class PatchUserUseCaseImpl implements CommandBus<PatchUserCommand, User> {

  private final TransactionWriteBoundary transactionWriteBoundary;
  private final EmailServiceImpl emailServiceImpl;
  private final UserServiceImpl userServiceImpl;

  @Override
  public User execute(final @NonNull PatchUserCommand patchUserCommand) {
    final EmailVo patchEmail =
        StringUtils.isBlank(patchUserCommand.email())
            ? null
            : EmailVoFactory.from(patchUserCommand.email());
    return transactionWriteBoundary.execute(
        () -> {
          if (Objects.nonNull(patchEmail) && emailServiceImpl.isEmailBlocked(patchEmail)) {
            throw new InvalidValueException(
                ExceptionMessage.EMAIL_NO_ALLOWED_MESSAGE + patchUserCommand.email(),
                FailureType.NON_RETRYABLE);
          }
          final User currentUser = userServiceImpl.findUserById(patchUserCommand.userId());
          final User resolvedUser =
              User.builder()
                  .userId(currentUser.userId())
                  .name(
                      StringUtils.isBlank(patchUserCommand.name())
                          ? currentUser.name()
                          : patchUserCommand.name())
                  .description(patchUserCommand.description().orElse(currentUser.description()))
                  .email(Objects.isNull(patchEmail) ? currentUser.email() : patchEmail)
                  .build();
          return userServiceImpl.patchUser(resolvedUser);
        });
  }
}
