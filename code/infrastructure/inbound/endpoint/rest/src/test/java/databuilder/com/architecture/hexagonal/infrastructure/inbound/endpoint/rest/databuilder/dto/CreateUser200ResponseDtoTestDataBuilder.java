package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto;

import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.GetAllUsers200ResponseAllOfDataInnerDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.CreateUser200ResponseDto;
import java.time.OffsetDateTime;

import com.architecture.hexagonal.domain.databuilder.model.vo.time.TestTime;
import lombok.Builder;

@Builder
public class CreateUser200ResponseDtoTestDataBuilder {

  @Builder.Default
  private OffsetDateTime date = OffsetDateTime.now(TestTime.FIXED_CLOCK);

  @Builder.Default
  private Integer status = 200;

  @Builder.Default
  private GetAllUsers200ResponseAllOfDataInnerDto userReadDto = GetAllUsers200ResponseAllOfDataInnerDtoTestDataBuilder.builder().build().userReadDto();

  public CreateUser200ResponseDto userResponseDto() {
    final CreateUser200ResponseDto userResponseDto = new CreateUser200ResponseDto();
    userResponseDto.setStatus(status);
    userResponseDto.setDate(date);
    userResponseDto.setData(userReadDto);

    return userResponseDto;
  }
}