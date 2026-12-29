package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.exception;

import lombok.Getter;
import lombok.NonNull;
import org.springframework.http.HttpStatus;

@Getter
public class RestApiException extends RuntimeException {

  private final HttpStatus status;

  public RestApiException(@NonNull final HttpStatus status, @NonNull final String detail) {
    super(detail);
    this.status = status;
  }
}
