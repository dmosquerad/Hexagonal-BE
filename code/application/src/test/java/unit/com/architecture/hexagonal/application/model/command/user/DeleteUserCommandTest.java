package com.architecture.hexagonal.application.model.command.user;

import com.architecture.hexagonal.application.databuilder.model.command.user.DeleteUserInputTestDataBuilder;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class DeleteUserCommandTest {

  @Test
  void shouldAcceptUserId() {
    Assertions.assertThatCode(
            () -> DeleteUserInputTestDataBuilder.builder().build().deleteUserInput())
        .doesNotThrowAnyException();
  }

  @Test
  void shouldRejectNullUserId() {
    Assertions.assertThatThrownBy(
            () -> DeleteUserInputTestDataBuilder.builder().userId(null).build().deleteUserInput())
        .isInstanceOf(IllegalArgumentException.class);
  }
}
