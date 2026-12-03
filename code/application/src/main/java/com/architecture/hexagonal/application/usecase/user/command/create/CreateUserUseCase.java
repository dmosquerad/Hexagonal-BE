package com.architecture.hexagonal.application.usecase.user.command.create;

import com.architecture.hexagonal.application.model.command.user.CreateUserCommand;
import com.architecture.hexagonal.application.port.in.command.CommandBus;
import com.architecture.hexagonal.domain.model.entity.user.User;

@FunctionalInterface
public interface CreateUserUseCase extends CommandBus<CreateUserCommand, User> {}
