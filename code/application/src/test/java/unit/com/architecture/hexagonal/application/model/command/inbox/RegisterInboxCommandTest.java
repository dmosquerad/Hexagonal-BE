package com.architecture.hexagonal.application.model.command.inbox;

import com.architecture.hexagonal.application.databuilder.model.command.inbox.RegisterInboxInputTestDataBuilder;
import java.util.stream.Stream;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class RegisterInboxCommandTest {

  @Test
  void shouldAcceptAllRequiredFields() {
    Assertions.assertThatCode(
            () -> RegisterInboxInputTestDataBuilder.builder().build().registerInboxInput())
        .doesNotThrowAnyException();
  }

  @ParameterizedTest
  @MethodSource("commandsWithNullRequiredFields")
  void shouldRejectNullRequiredFields(final Executable commandCreation) {
    Assertions.assertThatThrownBy(commandCreation::execute)
        .isInstanceOf(IllegalArgumentException.class);
  }

  private static Stream<Executable> commandsWithNullRequiredFields() {
    return Stream.of(
        () ->
            RegisterInboxInputTestDataBuilder.builder()
                .messageHeader(null)
                .build()
                .registerInboxInput(),
        () -> RegisterInboxInputTestDataBuilder.builder().data(null).build().registerInboxInput(),
        () ->
            RegisterInboxInputTestDataBuilder.builder()
                .aggregateType(null)
                .build()
                .registerInboxInput(),
        () -> RegisterInboxInputTestDataBuilder.builder().action(null).build().registerInboxInput(),
        () ->
            RegisterInboxInputTestDataBuilder.builder()
                .createdAt(null)
                .build()
                .registerInboxInput());
  }
}
