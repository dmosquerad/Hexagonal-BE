package com.architecture.hexagonal.application.usecase.user.command.patch;

import com.architecture.hexagonal.application.model.command.user.PatchUserCommand;
import com.architecture.hexagonal.application.port.in.command.CommandBus;
import com.architecture.hexagonal.domain.model.entity.user.User;

@FunctionalInterface
public interface PatchUserUseCase extends CommandBus<PatchUserCommand, User> {}
