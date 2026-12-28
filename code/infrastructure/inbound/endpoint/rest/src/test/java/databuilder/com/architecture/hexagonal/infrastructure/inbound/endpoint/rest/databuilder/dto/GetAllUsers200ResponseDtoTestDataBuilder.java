package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto;

import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.GetAllUsers200ResponseAllOfDataInnerDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.GetAllUsers200ResponseDto;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;

import com.architecture.hexagonal.domain.databuilder.model.vo.time.TestTime;
import lombok.Builder;

@Builder
public class GetAllUsers200ResponseDtoTestDataBuilder {

  @Builder.Default
  private OffsetDateTime date = OffsetDateTime.now(TestTime.FIXED_CLOCK);

  @Builder.Default
  private Integer status = 200;

  @Builder.Default
  private List<GetAllUsers200ResponseAllOfDataInnerDto> userReadDto = Collections.singletonList(GetAllUsers200ResponseAllOfDataInnerDtoTestDataBuilder
      .builder()
      .build()
      .userReadDto());

  public GetAllUsers200ResponseDto usersResponseDto() {
    final GetAllUsers200ResponseDto usersResponseDto = new GetAllUsers200ResponseDto();
    usersResponseDto.setStatus(status);
    usersResponseDto.setDate(this.date);
    usersResponseDto.setData(this.userReadDto);

    return usersResponseDto;
  }
}
