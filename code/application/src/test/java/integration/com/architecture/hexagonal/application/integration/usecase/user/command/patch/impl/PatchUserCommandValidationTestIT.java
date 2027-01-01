package com.architecture.hexagonal.application.integration.usecase.user.command.patch.impl;

import com.architecture.hexagonal.application.model.command.user.PatchUserCommand;
import com.architecture.hexagonal.application.model.vo.patch.PatchField;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class PatchUserCommandValidationTestIT {

  private final UUID userId = UUID.fromString("00000000-0000-0000-0000-000000000001");

  @Test
  void shouldRejectNullRequiredFields() {
    Assertions.assertThatThrownBy(
            () ->
                new PatchUserCommand(
                    null, PatchField.omitted(), PatchField.omitted(), PatchField.omitted()))
        .isInstanceOf(IllegalArgumentException.class);
    Assertions.assertThatThrownBy(
            () ->
                new PatchUserCommand(
                    userId, null, PatchField.omitted(), PatchField.omitted()))
        .isInstanceOf(IllegalArgumentException.class);
    Assertions.assertThatThrownBy(
            () ->
                new PatchUserCommand(
                    userId, PatchField.omitted(), null, PatchField.omitted()))
        .isInstanceOf(IllegalArgumentException.class);
    Assertions.assertThatThrownBy(
            () ->
                new PatchUserCommand(
                    userId, PatchField.omitted(), PatchField.omitted(), null))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void shouldRejectPresentNullNameOrEmail() {
    Assertions.assertThatThrownBy(
            () ->
                new PatchUserCommand(
                    userId,
                    PatchField.present(null),
                    PatchField.omitted(),
                    PatchField.omitted()))
        .isInstanceOf(IllegalArgumentException.class);
    Assertions.assertThatThrownBy(
            () ->
                new PatchUserCommand(
                    userId,
                    PatchField.omitted(),
                    PatchField.present(null),
                    PatchField.omitted()))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
