package com.architecture.hexagonal.application.port.in.command;

import java.util.function.Function;
import java.util.function.Supplier;

@FunctionalInterface
public interface CommandBus<I, O> extends Function<I, O> {

  O execute(I command);

  @Override
  default O apply(final I command) {
    return execute(command);
  }

  @FunctionalInterface
  interface WithoutInput<O> extends Supplier<O> {

    O execute();

    @Override
    default O get() {
      return execute();
    }
  }
}
