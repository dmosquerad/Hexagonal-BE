package com.architecture.hexagonal.application.port.in.query;

import java.util.function.Function;
import java.util.function.Supplier;

@FunctionalInterface
public interface QueryBus<I, O> extends Function<I, O> {

  O query(I query);

  @Override
  default O apply(final I query) {
    return query(query);
  }

  @FunctionalInterface
  interface WithoutInput<O> extends Supplier<O> {

    O query();

    @Override
    default O get() {
      return query();
    }
  }
}
