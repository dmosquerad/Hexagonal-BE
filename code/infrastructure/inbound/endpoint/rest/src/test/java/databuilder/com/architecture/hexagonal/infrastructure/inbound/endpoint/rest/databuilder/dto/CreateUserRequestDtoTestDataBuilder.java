package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto;

import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.CreateUserRequestDto;
import lombok.Builder;

@Builder
public class CreateUserRequestDtoTestDataBuilder {

  @Builder.Default
  private String email = "test@example.com";

  @Builder.Default
  private String name = "Test User";

  @Builder.Default private String description = "Test user description";

  public CreateUserRequestDto createUserRequestDto() {
    final CreateUserRequestDto requestDto = new CreateUserRequestDto();
    requestDto.email(email);
    requestDto.setName(name);
    requestDto.description(description);

    return requestDto;
  }
}