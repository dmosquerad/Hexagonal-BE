package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto;

import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.PatchUserByUuidRequestDto;
import lombok.Builder;

@Builder
public class PatchUserByUuidRequestDtoTestDataBuilder {

  @Builder.Default
  private String email = "test@example.com";

  @Builder.Default
  private String name = "Test User";

  @Builder.Default private String description = "Test user description";

  public PatchUserByUuidRequestDto userPatchDto() {
    final PatchUserByUuidRequestDto userPatchDto = new PatchUserByUuidRequestDto();
    userPatchDto.email(email);
    userPatchDto.setName(name);
    userPatchDto.description(description);

    return userPatchDto;
  }
}