package com.architecture.hexagonal.application.model.command.user;

import com.architecture.hexagonal.application.databuilder.model.command.user.UpdateUserInputTestDataBuilder;
import java.util.stream.Stream;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class UpdateUserCommandTest {

  @Test
  void shouldAcceptAllRequiredFields() {
    Assertions.assertThatCode(
            () -> UpdateUserInputTestDataBuilder.builder().build().updateUserInput())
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
        () -> UpdateUserInputTestDataBuilder.builder().userId(null).build().updateUserInput(),
        () -> UpdateUserInputTestDataBuilder.builder().name(null).build().updateUserInput(),
        () -> UpdateUserInputTestDataBuilder.builder().email(null).build().updateUserInput());
  }
}
