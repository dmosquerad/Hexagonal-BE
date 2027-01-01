package com.architecture.hexagonal.application.model.vo.payload;

import com.architecture.hexagonal.application.databuilder.model.vo.payload.MessageHeaderTestDataBuilder;
import java.util.stream.Stream;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class MessageHeaderTest {

  @ParameterizedTest
  @MethodSource("headersWithNullRequiredFields")
  void shouldRejectNullRequiredFields(final Executable headerCreation) {
    Assertions.assertThatThrownBy(headerCreation::execute)
        .isInstanceOf(IllegalArgumentException.class);
  }

  private static Stream<Executable> headersWithNullRequiredFields() {
    return Stream.of(
        () -> MessageHeaderTestDataBuilder.builder().messageId(null).build().messageHeader(),
        () -> MessageHeaderTestDataBuilder.builder().messageDate(null).build().messageHeader());
  }
}
