package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.converter;

import com.architecture.hexagonal.application.model.vo.patch.PatchField;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.openapitools.jackson.nullable.JsonNullable;

class PatchFieldConverterTest {

  @Test
  void toPatchFieldShouldReturnOmittedWhenStringIsNull() {
    final PatchField<String> result = PatchFieldConverter.toPatchField((String) null);

    Assertions.assertThat(result).isEqualTo(PatchField.omitted());
  }

  @Test
  void toPatchFieldShouldReturnOmittedWhenJsonNullableIsNullOrUndefined() {
    final JsonNullable<String> nullValue = null;
    final PatchField<String> nullResult = PatchFieldConverter.toPatchField(nullValue);
    final PatchField<String> undefinedResult =
        PatchFieldConverter.toPatchField(JsonNullable.undefined());

    Assertions.assertThat(nullResult).isEqualTo(PatchField.omitted());
    Assertions.assertThat(undefinedResult).isEqualTo(PatchField.omitted());
  }

  @Test
  void toPatchFieldShouldPreserveExplicitNullWhenJsonNullableIsPresent() {
    final PatchField<String> result = PatchFieldConverter.toPatchField(JsonNullable.of(null));

    Assertions.assertThat(result).isEqualTo(PatchField.<String>present(null));
  }
}
