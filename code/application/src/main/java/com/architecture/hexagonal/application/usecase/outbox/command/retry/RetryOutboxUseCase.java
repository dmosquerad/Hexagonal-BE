package com.architecture.hexagonal.application.usecase.outbox.command.retry;

import com.architecture.hexagonal.application.port.in.command.CommandBus;

@FunctionalInterface
public interface RetryOutboxUseCase extends CommandBus.WithoutInput<Void> {}
