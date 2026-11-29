package com.architecture.hexagonal.application.port.in.query;

public interface QueryHandler {

  interface WithInput<Q, R> extends QueryHandler {

    R handle(Q query);
  }

  interface WithoutInput<R> extends QueryHandler {

    R handle();
  }
}
