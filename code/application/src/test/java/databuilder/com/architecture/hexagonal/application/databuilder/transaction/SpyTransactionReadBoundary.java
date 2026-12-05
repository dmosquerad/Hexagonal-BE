package com.architecture.hexagonal.application.databuilder.transaction;

import com.architecture.hexagonal.domain.port.out.transaction.TransactionReadBoundary;
import java.util.function.Supplier;

public final class SpyTransactionReadBoundary implements TransactionReadBoundary {

  @Override
  public <T> T execute(final Supplier<T> action) {
    return action.get();
  }
}
