package com.architecture.hexagonal.application.usecase.inbox.command.persist;

import com.architecture.hexagonal.application.model.command.inbox.RegisterInboxCommand;
import com.architecture.hexagonal.application.port.in.command.CommandBus;
import com.architecture.hexagonal.domain.model.entity.inbox.Inbox;

@FunctionalInterface
public interface PersistInboxUseCase extends CommandBus<RegisterInboxCommand, Inbox> {}
