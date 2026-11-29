package com.architecture.hexagonal.application.usecase.inbox.command.persist;

import com.architecture.hexagonal.application.model.command.inbox.RegisterInboxCommand;
import com.architecture.hexagonal.application.port.in.command.CommandHandler;
import com.architecture.hexagonal.domain.model.entity.inbox.Inbox;

public interface PersistInboxUseCase
    extends CommandHandler.WithInput<RegisterInboxCommand, Inbox> {}
