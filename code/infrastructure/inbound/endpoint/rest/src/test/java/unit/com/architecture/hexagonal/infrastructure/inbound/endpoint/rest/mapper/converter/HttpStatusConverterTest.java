package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.converter;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class HttpStatusConverterTest {

  @Test
  void toHttpStatusCodeShouldConvertStatusNameToCode() {
    final Integer result = HttpStatusConverter.toHttpStatusCode("OK");

    Assertions.assertThat(result).isEqualTo(HttpStatus.OK.value());
  }

  @Test
  void toHttpStatusCodeShouldConvertCreatedStatusNameToCode() {
    final Integer result = HttpStatusConverter.toHttpStatusCode("CREATED");

    Assertions.assertThat(result).isEqualTo(HttpStatus.CREATED.value());
  }

  @Test
  void toHttpStatusCodeShouldRejectUnknownStatusName() {
    Assertions.assertThatThrownBy(() -> HttpStatusConverter.toHttpStatusCode("UNKNOWN"))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
