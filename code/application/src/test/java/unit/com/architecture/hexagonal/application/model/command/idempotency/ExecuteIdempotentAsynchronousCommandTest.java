package com.architecture.hexagonal.application.model.command.idempotency;

import com.architecture.hexagonal.application.databuilder.model.command.idempotency.ExecuteIdempotentAsynchronousCommandTestDataBuilder;
import java.util.stream.Stream;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class ExecuteIdempotentAsynchronousCommandTest {

  @Test
  void shouldAcceptAllRequiredFields() {
    Assertions.assertThatCode(
            () ->
                ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
                    .build()
                    .executeIdempotentAsynchronousCommand())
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
            ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
                .idempotencyId(null)
                .build()
                .executeIdempotentAsynchronousCommand(),
        () ->
            ExecuteIdempotentAsynchronousCommandTestDataBuilder.builder()
                .action(null)
                .build()
                .executeIdempotentAsynchronousCommand());
  }
}
