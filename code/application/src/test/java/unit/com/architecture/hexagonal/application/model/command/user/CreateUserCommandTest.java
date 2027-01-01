package com.architecture.hexagonal.application.model.command.user;

import com.architecture.hexagonal.application.databuilder.model.command.user.CreateUserInputTestDataBuilder;
import java.util.stream.Stream;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class CreateUserCommandTest {

  @Test
  void shouldAcceptAllRequiredFields() {
    Assertions.assertThatCode(
            () -> CreateUserInputTestDataBuilder.builder().build().createUserInput())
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
        () -> CreateUserInputTestDataBuilder.builder().email(null).build().createUserInput(),
        () -> CreateUserInputTestDataBuilder.builder().name(null).build().createUserInput());
  }
}
