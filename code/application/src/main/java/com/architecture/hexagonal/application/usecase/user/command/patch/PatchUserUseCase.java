package com.architecture.hexagonal.application.usecase.user.command.patch;

import com.architecture.hexagonal.application.model.command.user.PatchUserCommand;
import com.architecture.hexagonal.application.port.in.command.CommandHandler;
import com.architecture.hexagonal.domain.model.entity.user.User;

public interface PatchUserUseCase extends CommandHandler.WithInput<PatchUserCommand, User> {}
