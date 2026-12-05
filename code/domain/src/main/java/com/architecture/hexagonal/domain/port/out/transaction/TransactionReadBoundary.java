package com.architecture.hexagonal.domain.port.out.transaction;

import java.util.function.Supplier;

public interface TransactionReadBoundary {

  <T> T execute(Supplier<T> action);
}
