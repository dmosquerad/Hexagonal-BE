package com.architecture.hexagonal.application.model.vo.patch;

public record PatchField<T>(boolean present, T value) {

  public static <T> PatchField<T> omitted() {
    return new PatchField<>(false, null);
  }

  public static <T> PatchField<T> present(T value) {
    return new PatchField<>(true, value);
  }

  public T orElse(T fallback) {
    return present ? value : fallback;
  }
}
