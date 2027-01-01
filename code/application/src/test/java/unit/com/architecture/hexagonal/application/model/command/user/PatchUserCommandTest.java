package com.architecture.hexagonal.application.model.command.user;

import com.architecture.hexagonal.application.databuilder.model.command.user.PatchUserInputTestDataBuilder;
import com.architecture.hexagonal.application.model.vo.patch.PatchField;
import java.util.stream.Stream;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class PatchUserCommandTest {

  @Test
  void shouldAllowUndefinedOptionalFields() {
    final PatchUserCommand command =
        PatchUserInputTestDataBuilder.builder()
            .name(PatchField.omitted())
            .email(PatchField.omitted())
            .description(PatchField.omitted())
            .build()
            .patchUserInput();

    Assertions.assertThat(command.name().present()).isFalse();
    Assertions.assertThat(command.email().present()).isFalse();
  }

  @ParameterizedTest
  @MethodSource("commandsWithInvalidFields")
  void shouldRejectNullRequiredAndPresentValues(final Executable commandCreation) {
    Assertions.assertThatThrownBy(commandCreation::execute)
        .isInstanceOf(IllegalArgumentException.class);
  }

  private static Stream<Executable> commandsWithInvalidFields() {
    return Stream.of(
        () -> PatchUserInputTestDataBuilder.builder().userId(null).build().patchUserInput(),
        () -> PatchUserInputTestDataBuilder.builder().name(null).build().patchUserInput(),
        () ->
            PatchUserInputTestDataBuilder.builder()
                .name(PatchField.present(null))
                .build()
                .patchUserInput(),
        () -> PatchUserInputTestDataBuilder.builder().email(null).build().patchUserInput(),
        () ->
            PatchUserInputTestDataBuilder.builder()
                .email(PatchField.present(null))
                .build()
                .patchUserInput(),
        () -> PatchUserInputTestDataBuilder.builder().description(null).build().patchUserInput());
  }
}
