package com.architecture.hexagonal.application.model.vo.time;

import com.architecture.hexagonal.application.databuilder.model.vo.time.DateTestDataBuilder;
import java.util.stream.Stream;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class DateTest {

  @ParameterizedTest
  @MethodSource("datesWithNullRequiredFields")
  void shouldRejectNullRequiredFields(final Executable dateCreation) {
    Assertions.assertThatThrownBy(dateCreation::execute)
        .isInstanceOf(IllegalArgumentException.class);
  }

  private static Stream<Executable> datesWithNullRequiredFields() {
    return Stream.of(
        () -> DateTestDataBuilder.builder().date(null).build().date(),
        () -> DateTestDataBuilder.builder().zone(null).build().date());
  }
}
