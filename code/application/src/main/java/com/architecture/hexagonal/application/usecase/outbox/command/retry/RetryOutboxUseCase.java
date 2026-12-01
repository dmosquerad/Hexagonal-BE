package com.architecture.hexagonal.application.usecase.outbox.command.retry;

import com.architecture.hexagonal.application.port.in.command.CommandHandler;

public interface RetryOutboxUseCase extends CommandHandler.WithoutInput<Void> {}
