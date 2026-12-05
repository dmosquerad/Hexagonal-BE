package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.converter;

import lombok.experimental.UtilityClass;
import org.mapstruct.Named;
import org.springframework.http.HttpStatus;

@UtilityClass
public final class HttpStatusConverter {

  public static final String TO_HTTP_STATUS_CODE = "toHttpStatusCode";

  @Named(TO_HTTP_STATUS_CODE)
  public static Integer toHttpStatusCode(final String status) {
    return HttpStatus.valueOf(status).value();
  }
}
