package com.architecture.hexagonal.application.model.vo.pagination;

import java.util.stream.Stream;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class PaginationTest {

  @Test
  void shouldAllowNullAndBoundaryValues() {
    Assertions.assertThatCode(() -> new Pagination(null, null)).doesNotThrowAnyException();
    Assertions.assertThatCode(() -> new Pagination(0, 1)).doesNotThrowAnyException();
  }

  @ParameterizedTest
  @MethodSource("invalidValues")
  void shouldRejectValuesOutsideTheAllowedRange(final Executable paginationCreation) {
    Assertions.assertThatThrownBy(paginationCreation::execute)
        .isInstanceOf(IllegalArgumentException.class);
  }

  private static Stream<Executable> invalidValues() {
    return Stream.of(() -> new Pagination(-1, 10), () -> new Pagination(1, 0));
  }
}
