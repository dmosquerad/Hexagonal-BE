package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto;

import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.GetAllUsers200ResponseAllOfDataInnerDto;
import java.util.UUID;
import lombok.Builder;

@Builder
public class GetAllUsers200ResponseAllOfDataInnerDtoTestDataBuilder {

  @Builder.Default
  private UUID userId = UUID.fromString("4059510b-ceb3-4d4c-913e-1759acbd62a4");

  @Builder.Default
  private String email = "test@example.com";

  @Builder.Default
  private String name = "Test User";

  @Builder.Default private String description = "Test user description";

  public GetAllUsers200ResponseAllOfDataInnerDto userReadDto() {
    final GetAllUsers200ResponseAllOfDataInnerDto userReadDto = new GetAllUsers200ResponseAllOfDataInnerDto();
    userReadDto.setUserId(userId);
    userReadDto.email(email);
    userReadDto.setName(name);
    userReadDto.description(description);

    return userReadDto;
  }
}
