package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.converter;

import com.architecture.hexagonal.application.model.vo.patch.PatchField;
import java.util.Objects;
import lombok.experimental.UtilityClass;
import org.mapstruct.Named;
import org.openapitools.jackson.nullable.JsonNullable;

@UtilityClass
public final class PatchFieldConverter {

  public static final String TO_PATCH_FIELD = "toPatchField";

  @Named(TO_PATCH_FIELD)
  public static <T> PatchField<T> toPatchField(final T value) {
    return Objects.isNull(value) ? PatchField.omitted() : PatchField.present(value);
  }

  @Named(TO_PATCH_FIELD)
  public static <T> PatchField<T> toPatchField(final JsonNullable<T> value) {
    return Objects.isNull(value) || !value.isPresent()
        ? PatchField.omitted()
        : PatchField.present(value.get());
  }
}
