package com.architecture.hexagonal.application.usecase.user.command.update;

import com.architecture.hexagonal.application.model.command.user.UpdateUserCommand;
import com.architecture.hexagonal.application.port.in.command.CommandHandler;
import com.architecture.hexagonal.domain.model.entity.user.User;

public interface UpdateUserUseCase extends CommandHandler.WithInput<UpdateUserCommand, User> {}
