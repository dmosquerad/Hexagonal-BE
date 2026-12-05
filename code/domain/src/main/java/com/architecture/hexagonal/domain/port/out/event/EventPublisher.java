package com.architecture.hexagonal.domain.port.out.event;

import java.util.function.Consumer;

@FunctionalInterface
public interface EventPublisher<E> extends Consumer<E> {

  void publish(E event);

  @Override
  default void accept(final E event) {
    publish(event);
  }
}
