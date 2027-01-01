package com.architecture.hexagonal.application.usecase.user.command.patch.impl;

import com.architecture.hexagonal.application.model.command.user.PatchUserCommand;
import com.architecture.hexagonal.application.model.vo.patch.PatchField;
import com.architecture.hexagonal.application.port.in.command.CommandBus;
import com.architecture.hexagonal.application.service.email.impl.EmailServiceImpl;
import com.architecture.hexagonal.application.service.user.impl.UserServiceImpl;
import com.architecture.hexagonal.domain.exception.ExceptionMessage;
import com.architecture.hexagonal.domain.exception.InvalidValueException;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.model.vo.email.EmailVo;
import com.architecture.hexagonal.domain.model.vo.exception.FailureType;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionWriteBoundary;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class PatchUserUseCaseImpl implements CommandBus<PatchUserCommand, User> {

  private final TransactionWriteBoundary transactionWriteBoundary;
  private final EmailServiceImpl emailServiceImpl;
  private final UserServiceImpl userServiceImpl;

  @Override
  public User execute(final @NonNull PatchUserCommand patchUserCommand) {
    final PatchField<String> patchName = patchUserCommand.name();
    final PatchField<EmailVo> patchEmail = patchUserCommand.email();
    return transactionWriteBoundary.execute(
        () -> {
          if (patchEmail.present() && emailServiceImpl.isEmailBlocked(patchEmail.value())) {
            throw new InvalidValueException(
                ExceptionMessage.EMAIL_NO_ALLOWED_MESSAGE + patchEmail.value().getEmail(),
                FailureType.NON_RETRYABLE);
          }
          final User currentUser = userServiceImpl.findUserById(patchUserCommand.userId());
          final User resolvedUser =
              User.builder()
                  .userId(currentUser.userId())
                  .name(
                      !patchName.present() || StringUtils.isBlank(patchName.value())
                          ? currentUser.name()
                          : patchName.value())
                  .description(patchUserCommand.description().orElse(currentUser.description()))
                  .email(patchEmail.present() ? patchEmail.value() : currentUser.email())
                  .build();
          return userServiceImpl.patchUser(resolvedUser);
        });
  }
}
