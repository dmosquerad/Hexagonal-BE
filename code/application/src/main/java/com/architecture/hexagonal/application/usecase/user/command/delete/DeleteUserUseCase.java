package com.architecture.hexagonal.application.usecase.user.command.delete;

import com.architecture.hexagonal.application.model.command.user.DeleteUserCommand;
import com.architecture.hexagonal.application.port.in.command.CommandBus;
import com.architecture.hexagonal.domain.model.entity.user.User;

@FunctionalInterface
public interface DeleteUserUseCase extends CommandBus<DeleteUserCommand, User> {}
