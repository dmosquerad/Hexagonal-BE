package com.architecture.hexagonal.application.model.command.idempotency;

import com.architecture.hexagonal.application.databuilder.model.command.idempotency.ExecuteIdempotentSynchronousCommandTestDataBuilder;
import java.util.stream.Stream;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class ExecuteIdempotentSynchronousCommandTest {

  @Test
  void shouldAcceptAllRequiredFields() {
    Assertions.assertThatCode(
            () ->
                ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
                    .build()
                    .executeIdempotentSynchronousCommand())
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
            ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
                .requestSnapshot(null)
                .build()
                .executeIdempotentSynchronousCommand(),
        () ->
            ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
                .action(null)
                .build()
                .executeIdempotentSynchronousCommand(),
        () ->
            ExecuteIdempotentSynchronousCommandTestDataBuilder.builder()
                .resultType(null)
                .build()
                .executeIdempotentSynchronousCommand());
  }
}
