package com.architecture.hexagonal.application.usecase.user.command.delete;

import com.architecture.hexagonal.application.model.command.user.DeleteUserCommand;
import com.architecture.hexagonal.application.port.in.command.CommandHandler;
import com.architecture.hexagonal.domain.model.entity.user.User;

public interface DeleteUserUseCase extends CommandHandler.WithInput<DeleteUserCommand, User> {}
