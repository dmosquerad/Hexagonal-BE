package com.architecture.hexagonal.application.model.vo.time;

import java.time.Instant;
import java.util.Objects;
import lombok.Builder;

@Builder
public record Date(Instant date, String zone) {

  public Date {
    if (!Objects.nonNull(date)) {
      throw new IllegalArgumentException("date must not be null");
    }
    if (!Objects.nonNull(zone)) {
      throw new IllegalArgumentException("zone must not be null");
    }
  }
}
