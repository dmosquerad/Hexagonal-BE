package com.architecture.hexagonal.application.usecase.user.command.create;

import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.application.port.in.command.CommandHandler;
import com.architecture.hexagonal.domain.model.entity.user.User;

public interface CreateUserUseCase extends CommandHandler.WithInput<CreateUserCommand, User> {}
