package com.architecture.hexagonal.application.usecase.inbox.command.retry;

import com.architecture.hexagonal.application.port.in.command.CommandHandler;

public interface RetryInboxUseCase extends CommandHandler.WithoutInput<Void> {}
