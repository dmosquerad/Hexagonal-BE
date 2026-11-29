package com.architecture.hexagonal.application.port.in.command;

public interface CommandHandler {

  interface WithInput<C, R> extends CommandHandler {

    R handle(C command);
  }

  interface WithoutInput<R> extends CommandHandler {

    R handle();
  }
}
