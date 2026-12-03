package com.architecture.hexagonal.application.usecase.user.command.update;

import com.architecture.hexagonal.application.model.command.user.UpdateUserCommand;
import com.architecture.hexagonal.application.port.in.command.CommandBus;
import com.architecture.hexagonal.domain.model.entity.user.User;

@FunctionalInterface
public interface UpdateUserUseCase extends CommandBus<UpdateUserCommand, User> {}
