package com.architecture.hexagonal.application.usecase.inbox.command.retry;

import com.architecture.hexagonal.application.port.in.command.CommandBus;

@FunctionalInterface
public interface RetryInboxUseCase extends CommandBus.WithoutInput<Void> {}
