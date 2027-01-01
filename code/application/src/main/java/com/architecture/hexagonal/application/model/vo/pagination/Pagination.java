package com.architecture.hexagonal.application.model.vo.pagination;

import java.util.Objects;
import lombok.Builder;

@Builder
public record Pagination(Integer page, Integer size) {

  public Pagination {
    if (Objects.nonNull(page) && page < 0) {
      throw new IllegalArgumentException("page must be greater than or equal to 0");
    }
    if (Objects.nonNull(size) && size < 1) {
      throw new IllegalArgumentException("size must be greater than or equal to 1");
    }
  }
}
