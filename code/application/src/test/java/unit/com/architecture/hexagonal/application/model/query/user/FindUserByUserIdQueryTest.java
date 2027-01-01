package com.architecture.hexagonal.application.model.query.user;

import com.architecture.hexagonal.application.databuilder.model.query.user.FindUserByUserIdInputTestDataBuilder;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class FindUserByUserIdQueryTest {

  @Test
  void shouldAcceptUserId() {
    Assertions.assertThatCode(
            () -> FindUserByUserIdInputTestDataBuilder.builder().build().findUserByUserIdInput())
        .doesNotThrowAnyException();
  }

  @Test
  void shouldRejectNullUserId() {
    Assertions.assertThatThrownBy(
            () ->
                FindUserByUserIdInputTestDataBuilder.builder()
                    .userId(null)
                    .build()
                    .findUserByUserIdInput())
        .isInstanceOf(IllegalArgumentException.class);
  }
}
