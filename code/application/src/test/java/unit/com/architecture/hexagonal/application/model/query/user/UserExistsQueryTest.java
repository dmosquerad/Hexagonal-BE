package com.architecture.hexagonal.application.model.query.user;

import com.architecture.hexagonal.application.databuilder.model.query.user.UserExistsInputTestDataBuilder;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class UserExistsQueryTest {

  @Test
  void shouldAcceptUserId() {
    Assertions.assertThatCode(
            () -> UserExistsInputTestDataBuilder.builder().build().userExistsInput())
        .doesNotThrowAnyException();
  }

  @Test
  void shouldRejectNullUserId() {
    Assertions.assertThatThrownBy(
            () -> UserExistsInputTestDataBuilder.builder().userId(null).build().userExistsInput())
        .isInstanceOf(IllegalArgumentException.class);
  }
}
